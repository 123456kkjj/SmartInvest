$ErrorActionPreference = 'Stop'
$tools = Split-Path -Parent $MyInvocation.MyCommand.Path
$app = Split-Path -Parent $tools
$key = "D:\DevRoot\DevProject\license-keys\license-private.pem"
$java = "D:\DevRoot\Env\Java\jdk-17\bin\java.exe"
if (-not (Test-Path $java)) { $java = "java" }

Write-Host "===== SmartInvest 激活码签发 =====" -ForegroundColor Cyan
if (-not (Test-Path $key)) {
  Write-Host "找不到私钥：$key" -ForegroundColor Red
  Read-Host "按回车退出"
  exit 1
}
if (-not (Test-Path "$app\target\classes")) {
  Write-Host "未编译，请先在 wangdao 目录执行：mvn -q -DskipTests compile" -ForegroundColor Red
  Read-Host "按回车退出"
  exit 1
}

$mc = Read-Host "请输入机器码（激活页显示的那串）"
$mc = $mc.Trim()
if ([string]::IsNullOrWhiteSpace($mc)) { Write-Host "机器码不能为空" -ForegroundColor Red; Read-Host "按回车退出"; exit 1 }

$cust = Read-Host "请输入客户名（可留空）"
$days = Read-Host "有效天数（0=永久，直接回车=3天）"
if ([string]::IsNullOrWhiteSpace($days)) { $days = "3" }
if ($days -notmatch '^\d+$') {
  Write-Host "有效天数必须是数字，例如 3；0 表示永久" -ForegroundColor Red
  Read-Host "按回车退出"
  exit 1
}
# PowerShell 5 原生调用会丢弃空字符串参数，导致 3 天被左移成客户名并签成永久。
# LicenseGenerator 将 "-" 识别为空客户名。
$custArg = if ([string]::IsNullOrWhiteSpace($cust)) { "-" } else { $cust }

if (-not (Test-Path "$app\target\dependency")) {
  Write-Host "首次运行，正在准备依赖（需要一点时间）..." -ForegroundColor Yellow
  Push-Location $app
  & mvn -q dependency:copy-dependencies "-DoutputDirectory=target/dependency"
  Pop-Location
}

$cp = "$app\target\classes;$app\target\dependency\*"
$code = & $java -cp $cp com.grgbanking.wangdao.base.license.tool.LicenseGenerator $key $mc $custArg $days
if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($code)) {
  Write-Host "签发失败，请检查机器码/私钥/编译状态" -ForegroundColor Red
  Read-Host "按回车退出"
  exit 1
}

Set-Clipboard -Value $code
Write-Host ""
Write-Host "激活码（已复制到剪贴板，直接粘贴发给客户）：" -ForegroundColor Green
Write-Host $code
Read-Host "按回车退出"
