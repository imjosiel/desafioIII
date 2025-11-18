$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$base = if ($env:BASE_URL) { $env:BASE_URL } else { 'http://localhost:8080' }
function GetJson($url) { Invoke-RestMethod -Uri $url -Method GET -Headers @{Accept='application/json'} }
function WaitApi($url) { for ($i=0; $i -lt 15; $i++) { try { GetJson $url | Out-Null; return $true } catch { Start-Sleep -Seconds 2 } }; throw "API indisponível em $url" }
function FindProduto($name) { $p = GetJson "$base/produtos?nome=$([uri]::EscapeDataString($name))"; ($p.content | Where-Object { $_.nome -eq $name } | Select-Object -First 1) }
function EnsureProduto($name,$descricao,$preco,$tipo,$ativo) { $e = FindProduto $name; if ($null -ne $e) { return $e } else { Invoke-RestMethod -Uri "$base/produtos" -Method POST -ContentType 'application/json' -Body (@{ nome=$name; descricao=$descricao; preco=$preco; tipo=$tipo; ativo=$ativo } | ConvertTo-Json) } }
function EnsurePedidoAberto() { Invoke-RestMethod -Uri "$base/pedidos" -Method POST -ContentType 'application/json' -Body (@{ status='ABERTO' } | ConvertTo-Json) }
function AddItem($pedidoId,$produtoId,$quantidade) { Invoke-RestMethod -Uri "$base/pedidos/$pedidoId/itens" -Method POST -ContentType 'application/json' -Body (@{ produtoId=$produtoId; quantidade=$quantidade } | ConvertTo-Json) }
function AplicarDesconto($pedidoId,$percentual) { Invoke-RestMethod -Uri "$base/pedidos/$pedidoId/desconto" -Method PUT -ContentType 'application/json' -Body (@{ percentual=$percentual } | ConvertTo-Json) }
function FecharPedido($pedidoId) { Invoke-RestMethod -Uri "$base/pedidos/$pedidoId" -Method PUT -ContentType 'application/json' -Body (@{ status='FECHADO' } | ConvertTo-Json) }
WaitApi "$base/produtos"
$nb = EnsureProduto 'Notebook 16GB' 'Notebook para desenvolvimento' 3500.00 'PRODUTO' $true
$mouse = EnsureProduto 'Mouse Gamer' 'Mouse com DPI ajustável' 150.00 'PRODUTO' $true
$cabo = EnsureProduto 'Cabo HDMI' 'Cabo 2m' 50.00 'PRODUTO' $false
$inst = EnsureProduto 'Instalação' 'Serviço de instalação e configuração' 200.00 'SERVICO' $true
$sup = EnsureProduto 'Suporte Técnico' 'Atendimento remoto' 120.00 'SERVICO' $true
$pA = EnsurePedidoAberto
AddItem $pA.id $nb.id 2 | Out-Null
AddItem $pA.id $inst.id 1 | Out-Null
AplicarDesconto $pA.id 10 | Out-Null
$pB = EnsurePedidoAberto
AddItem $pB.id $mouse.id 1 | Out-Null
AddItem $pB.id $sup.id 1 | Out-Null
FecharPedido $pB.id | Out-Null
$prod = GetJson "$base/produtos"
$ped = GetJson "$base/pedidos"
Write-Output ("Produtos: " + $prod.totalElements)
Write-Output ("Pedidos: " + $ped.totalElements)