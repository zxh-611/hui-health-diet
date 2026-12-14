# 启动后端（会提示输入 MySQL 密码，不把密码写进代码）
# 用法：powershell -ExecutionPolicy Bypass -File .\启动后端.ps1
# 也可以直接传参：.\启动后端.ps1 -DbPassword 你的密码

param(
  [string]$DbPassword,
  [string]$DbUser = 'root'
)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot

if (-not $DbPassword) {
  $secure = Read-Host "请输入 MySQL 用户 $DbUser 的密码" -AsSecureString
  $DbPassword = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure))
}

$env:DB_USER = $DbUser
$env:DB_PASSWORD = $DbPassword

$jar = Join-Path $root 'backend\target\health-diet-1.0.0.jar'
if (Test-Path $jar) {
  Write-Host '使用已打包的 jar 启动（http://localhost:8080）...' -ForegroundColor Cyan
  & java -jar $jar
} else {
  Write-Host '未找到 jar，改用 Maven 启动（首次会下载依赖）...' -ForegroundColor Cyan
  Push-Location (Join-Path $root 'backend')
  try { & mvn spring-boot:run } finally { Pop-Location }
}
