#!/usr/bin/env bash
set -euo pipefail
BASE_URL="${BASE_URL:-http://localhost:8080}"
hdr=(-H "Accept: application/json" -H "Content-Type: application/json")
wait_api(){ for i in {1..15}; do curl -sf "${BASE_URL}/produtos" >/dev/null && return 0 || sleep 2; done; echo "API indisponível"; exit 1; }
find_prod(){ name="$1"; curl -s "${BASE_URL}/produtos?nome=$(printf %s "$name" | sed 's/ /%20/g')" | jq -r '.content[0].id // empty'; }
ensure_prod(){ name="$1"; desc="$2"; preco="$3"; tipo="$4"; ativo="$5"; id=$(find_prod "$name"); if [ -z "$id" ]; then id=$(curl -s -X POST "${BASE_URL}/produtos" "${hdr[@]}" -d "{\"nome\":\"$name\",\"descricao\":\"$desc\",\"preco\":$preco,\"tipo\":\"$tipo\",\"ativo\":$ativo}" | jq -r '.id'); fi; echo "$id"; }
pedido_aberto(){ curl -s -X POST "${BASE_URL}/pedidos" "${hdr[@]}" -d '{"status":"ABERTO"}' | jq -r '.id'; }
add_item(){ pid="$1"; prod="$2"; q="$3"; curl -s -X POST "${BASE_URL}/pedidos/${pid}/itens" "${hdr[@]}" -d "{\"produtoId\":\"$prod\",\"quantidade\":$q}" >/dev/null; }
aplicar_desc(){ pid="$1"; perc="$2"; curl -s -X PUT "${BASE_URL}/pedidos/${pid}/desconto" "${hdr[@]}" -d "{\"percentual\":$perc}" >/dev/null; }
fechar_pedido(){ pid="$1"; curl -s -X PUT "${BASE_URL}/pedidos/${pid}" "${hdr[@]}" -d '{"status":"FECHADO"}' >/dev/null; }
wait_api
nb=$(ensure_prod "Notebook 16GB" "Notebook para desenvolvimento" 3500.00 "PRODUTO" true)
mouse=$(ensure_prod "Mouse Gamer" "Mouse com DPI ajustável" 150.00 "PRODUTO" true)
cabo=$(ensure_prod "Cabo HDMI" "Cabo 2m" 50.00 "PRODUTO" false)
inst=$(ensure_prod "Instalação" "Serviço de instalação e configuração" 200.00 "SERVICO" true)
sup=$(ensure_prod "Suporte Técnico" "Atendimento remoto" 120.00 "SERVICO" true)
pA=$(pedido_aberto)
add_item "$pA" "$nb" 2
add_item "$pA" "$inst" 1
aplicar_desc "$pA" 10
pB=$(pedido_aberto)
add_item "$pB" "$mouse" 1
add_item "$pB" "$sup" 1
fechar_pedido "$pB"
curl -s "${BASE_URL}/produtos" | jq -r '"Produtos: " + (.totalElements|tostring)'
curl -s "${BASE_URL}/pedidos" | jq -r '"Pedidos: " + (.totalElements|tostring)'