$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080'

function GetJson($url) { Invoke-RestMethod -Uri $url -Method GET -Headers @{Accept='application/json'} }
function FindProdutoId($name) {
  $page = GetJson "$base/produtos?nome=$([uri]::EscapeDataString($name))"
  $p = $page.content | Where-Object { $_.nome -eq $name } | Select-Object -First 1
  return $p.id
}

# Ping API
for ($i=0; $i -lt 8; $i++) { try { GetJson "$base/produtos" | Out-Null; break } catch { Start-Sleep -Seconds 2 } }

$notebookId = FindProdutoId 'Notebook 16GB'
$caboId = FindProdutoId 'Cabo HDMI'

$pedAberto = GetJson "$base/pedidos?status=ABERTO"
$pedFechado = GetJson "$base/pedidos?status=FECHADO"
$pedidoAbertoId = $pedAberto.content[0].id
$pedidoFechadoId = $pedFechado.content[0].id

$itensAberto = GetJson "$base/pedidos/$pedidoAbertoId/itens"
$itemPrimeiroId = $itensAberto.content[0].id

$postmanPath = Join-Path $PSScriptRoot 'postman_collection.json'
$insomniaPath = Join-Path $PSScriptRoot 'insomnia_export.json'

function FillFile($path) {
  $text = Get-Content -Raw -Path $path
  $text = $text.Replace('<UUID PRODUTO>', $notebookId)
  $text = $text.Replace('<UUID PEDIDO>', $pedidoAbertoId)
  $text = $text.Replace('<UUID FECHADO>', $pedidoFechadoId)
  $text = $text.Replace('<UUID CABO HDMI>', $caboId)
  $text = $text.Replace('<UUID ASSOCIADO>', $notebookId)
  $text = $text.Replace('<UUID ITEM>', $itemPrimeiroId)
  Set-Content -Path $path -Value $text -Encoding UTF8
}

FillFile $postmanPath
FillFile $insomniaPath
Write-Output 'Collections atualizadas com IDs reais.'