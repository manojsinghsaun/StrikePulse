param([switch]$Initialize, [string]$AdminUser = 'root')

$mysql = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'
$credentialDirectory = Join-Path $env:LOCALAPPDATA 'StrikePulse\mysql'
$credentialPath = Join-Path $credentialDirectory 'native-app.credential.xml'

if (!(Test-Path -LiteralPath $credentialPath)) {
    if (!$Initialize) {
        throw 'Database credentials are missing. Run with -Initialize first.'
    }
    $random = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $bytes = New-Object byte[] 32
        $random.GetBytes($bytes)
        $password = [Convert]::ToBase64String($bytes) + 'aA1!'
    } finally {
        $random.Dispose()
    }
    $null = New-Item -ItemType Directory -Path $credentialDirectory -Force
    $credential = [PSCredential]::new('strikepulse_app', (ConvertTo-SecureString $password -AsPlainText -Force))
    $credential | Export-Clixml -LiteralPath $credentialPath
}

$appCredential = Import-Clixml -LiteralPath $credentialPath
if ($Initialize) {
    if (!(Test-Path -LiteralPath $mysql)) {
        throw 'MySQL client was not found at the configured installation path.'
    }
    $previousPassword = $env:MYSQL_PWD
    try {
        $env:MYSQL_PWD = $appCredential.GetNetworkCredential().Password
        & $mysql --no-defaults --protocol=TCP --host=127.0.0.1 --port=3306 --ssl-mode=REQUIRED --user=strikepulse_app --database=strikepulse --batch --execute='SELECT 1' *> $null
        $alreadyProvisioned = $LASTEXITCODE -eq 0
    } finally {
        if ($null -eq $previousPassword) { Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue }
        else { $env:MYSQL_PWD = $previousPassword }
    }

    if (!$alreadyProvisioned) {
        $password = $appCredential.GetNetworkCredential().Password
        $sql = @"
CREATE DATABASE IF NOT EXISTS strikepulse CHARACTER SET utf8mb4;
CREATE USER 'strikepulse_app'@'localhost' IDENTIFIED BY '$password';
GRANT ALL PRIVILEGES ON strikepulse.* TO 'strikepulse_app'@'localhost';
"@
        Write-Host 'Enter your existing MySQL administrator password when prompted.'
        $sql | & $mysql --no-defaults --protocol=TCP --host=127.0.0.1 --port=3306 --ssl-mode=REQUIRED "--user=$AdminUser" --password --batch
        if ($LASTEXITCODE -ne 0) {
            throw 'MySQL provisioning failed. The generated application credential was preserved locally. Review the error before retrying.'
        }
    }
}

$env:STRIKEPULSE_DB_USER = $appCredential.UserName
$env:STRIKEPULSE_DB_PASSWORD = $appCredential.GetNetworkCredential().Password
$env:STRIKEPULSE_DB_URL = 'jdbc:mysql://127.0.0.1:3306/strikepulse?sslMode=REQUIRED'
