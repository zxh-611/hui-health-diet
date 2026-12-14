# 一键导入数据库：先执行建表脚本，再导入初始化数据
# 用法：在 health-diet 目录下右键“使用 PowerShell 运行”，或执行 powershell -ExecutionPolicy Bypass -File .\sql\导入数据库.ps1

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot

$candidates = @(
  'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe',
  'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe'
)
$mysql = $candidates | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $mysql) {
  $cmd = Get-Command mysql -ErrorAction SilentlyContinue
  if ($cmd) { $mysql = $cmd.Source }
}
if (-not $mysql) {
  Write-Host '没有找到 mysql.exe，请确认已安装 MySQL 8 并把 bin 目录加入 PATH。' -ForegroundColor Red
  exit 1
}

$user = Read-Host '请输入 MySQL 用户名（直接回车使用 root）'
if ([string]::IsNullOrWhiteSpace($user)) { $user = 'root' }
$secure = Read-Host "请输入 $user 的密码" -AsSecureString
$plain = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
  [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure))

$schema = Join-Path $root 'sql\schema.sql'
$data = Join-Path $root 'sql\data.sql'

Write-Host "使用 $mysql 导入 $schema ..." -ForegroundColor Cyan
& $mysql "-u$user" "-p$plain" --default-character-set=utf8mb4 -e "source $schema"
if ($LASTEXITCODE -ne 0) { Write-Host '建表失败，请检查密码与 MySQL 服务状态。' -ForegroundColor Red; exit 1 }

Write-Host "导入初始数据 $data ..." -ForegroundColor Cyan
& $mysql "-u$user" "-p$plain" --default-character-set=utf8mb4 -e "source $data"
if ($LASTEXITCODE -ne 0) { Write-Host '数据导入失败。' -ForegroundColor Red; exit 1 }

& $mysql "-u$user" "-p$plain" --default-character-set=utf8mb4 -e "use health_diet; show tables; select count(*) as 用户数 from sys_user; select count(*) as 食谱数 from recipe;"
Write-Host '完成。数据库 health_diet 已就绪。' -ForegroundColor Green
