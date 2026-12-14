#!/usr/bin/env bash
# =============================================================================
# testar-api.sh - testa automaticamente os cenários do enunciado
# =============================================================================
# COMO USAR (no VS Code):
#   1. Crie o banco VAZIO e rode a aplicação (botão Run).
#   2. Abra um terminal Git Bash (setinha ao lado do "+" no painel de terminal).
#   3. Rode:  bash scripts/testar-api.sh
#
# Cada linha mostra [OK] ou [FALHOU], o código HTTP esperado e o recebido,
# e logo abaixo o JSON devolvido pela API.
#
# ATENÇÃO: o script CRIA dados e conta os ids a partir de 1. Para rodar de
# novo, apague e recrie o banco e reinicie a aplicação.
# =============================================================================

BASE_URL="${BASE_URL:-http://localhost:8080}"
AUTH="avaliador:senai123"
PASSOU=0
FALHOU=0
RESPOSTA="${TMPDIR:-/tmp}/resposta_api.json"

# Uso: testar "<descrição>" <código esperado> <MÉTODO> <rota> ['<json>'] [credenciais]
#      (passe "" nas credenciais para testar sem login)
testar() {
  local descricao="$1" esperado="$2" metodo="$3" rota="$4" corpo="$5" credenciais="${6-$AUTH}"
  local args=(-s -o "$RESPOSTA" -w "%{http_code}" -X "$metodo" "$BASE_URL$rota")
  [ -n "$credenciais" ] && args+=(-u "$credenciais")
  [ -n "$corpo" ] && args+=(-H "Content-Type: application/json" -d "$corpo")
  local recebido
  recebido=$(curl "${args[@]}")
  if [ "$recebido" == "$esperado" ]; then
    echo "[OK]      $descricao (esperado $esperado, recebido $recebido)"
    PASSOU=$((PASSOU + 1))
  else
    echo "[FALHOU]  $descricao (esperado $esperado, recebido $recebido)"
    FALHOU=$((FALHOU + 1))
  fi
  echo "          resposta: $(cat "$RESPOSTA")"
}

# Confere se um trecho aparece na ÚLTIMA resposta (ex.: um campo calculado)
conferir() {
  local descricao="$1" trecho="$2"
  if grep -q -- "$trecho" "$RESPOSTA"; then
    echo "[OK]      $descricao (contém $trecho)"
    PASSOU=$((PASSOU + 1))
  else
    echo "[FALHOU]  $descricao (esperava encontrar $trecho)"
    FALHOU=$((FALHOU + 1))
  fi
}

# Datas relativas a HOJE (funciona no Git Bash e no Linux): dia +3 -> 2027-03-13
dia() { date -d "+$1 day" +%Y-%m-%d; }

resultado() {
  echo
  echo "===== RESULTADO: $PASSOU passaram, $FALHOU falharam ====="
  [ "$FALHOU" -eq 0 ]
}

# Atalhos para montar os JSONs
tec() { echo "{\"nome\":\"$1\",\"email\":\"$2\",\"area\":\"$3\",\"ativo\":$4}"; }
cha() { echo "{\"titulo\":\"$1\",\"descricao\":\"Descrição do problema\",\"solicitante\":\"Juliana Costa\",\"emailSolicitante\":\"juliana@empresa.com\",\"area\":\"$2\",\"prioridade\":\"$3\"}"; }

echo "===== SEGURANÇA ====="
testar "GET /status é público"                     200 GET /status "" ""
testar "Sem credenciais -> 401"                    401 GET /chamados "" ""
testar "Senha errada -> 401"                       401 GET /tecnicos "" "avaliador:123"

echo; echo "===== TÉCNICOS ====="
testar "Técnico 1 (REDES)"                         201 POST /tecnicos "$(tec 'Rafael Torres' rafael@empresa.com REDES true)"
testar "Técnico 2 (SOFTWARE)"                      201 POST /tecnicos "$(tec 'Paula Reis' paula@empresa.com SOFTWARE true)"
testar "Técnico 3 (HARDWARE, INATIVO)"             201 POST /tecnicos "$(tec 'Inativo' inativo@empresa.com HARDWARE false)"
testar "Técnico 4 (REDES)"                         201 POST /tecnicos "$(tec 'Marcos Lima' marcos@empresa.com REDES true)"
testar "E-mail duplicado (maiúsculas) -> 409"      409 POST /tecnicos "$(tec 'X' RAFAEL@empresa.com REDES true)"
testar "E-mail inválido -> 400"                    400 POST /tecnicos "$(tec 'X' rafael-empresa REDES true)"
testar "Área inválida -> 400"                      400 POST /tecnicos "$(tec 'X' x@empresa.com ELETRICA true)"
testar "Sem área -> 400"                           400 POST /tecnicos '{"nome":"X","email":"x@empresa.com"}'
testar "Filtro ?area=REDES"                        200 GET "/tecnicos?area=REDES"
conferir "Achou o Marcos"                          '"Marcos Lima"'
testar "Buscar inexistente -> 404"                 404 GET /tecnicos/999

echo; echo "===== ABERTURA DE CHAMADOS ====="
testar "Chamado 1 (REDES)"                         201 POST /chamados "$(cha 'Sem internet' REDES ALTA)"
conferir "Status ABERTO"                           '"status":"ABERTO"'
conferir "Sem técnico"                             '"tecnico":null'
conferir "Sem data de atendimento"                 '"dataInicioAtendimento":null'
for i in 2 3 4 5 6; do
  testar "Chamado $i (REDES)"                      201 POST /chamados "$(cha "Rede $i" REDES MEDIA)"
done
testar "Chamado 7 (SOFTWARE, CRITICA)"             201 POST /chamados "$(cha 'ERP fora do ar' SOFTWARE CRITICA)"
testar "Prioridade inválida -> 400"                400 POST /chamados "$(cha 'X' REDES URGENTE)"
testar "Título vazio -> 400"                       400 POST /chamados "$(cha '' REDES BAIXA)"
testar "Título com 121 caracteres -> 400"          400 POST /chamados "$(cha "$(printf 'a%.0s' {1..121})" REDES BAIXA)"
testar "E-mail do solicitante inválido -> 400"     400 POST /chamados '{"titulo":"X","descricao":"Y","solicitante":"Z","emailSolicitante":"invalido","area":"REDES","prioridade":"BAIXA"}'
testar "Buscar chamado inexistente -> 404"         404 GET /chamados/999

echo; echo "===== ATRIBUIÇÃO ====="
testar "Atribuir chamado 1 ao técnico 1"           200 PATCH /chamados/1/atribuicao '{"tecnicoId":1}'
conferir "EM_ATENDIMENTO"                          '"status":"EM_ATENDIMENTO"'
conferir "Técnico resumido"                        '"tecnico":{"id":1,"nome":"Rafael Torres","area":"REDES"}'
testar "Atribuir chamado 2 ao técnico 1"           200 PATCH /chamados/2/atribuicao '{"tecnicoId":1}'
testar "Atribuir chamado 3 ao técnico 1"           200 PATCH /chamados/3/atribuicao '{"tecnicoId":1}'
testar "4º chamado do técnico 1 -> 422"            422 PATCH /chamados/4/atribuicao '{"tecnicoId":1}'
testar "Chamado 4 para o técnico 4"                200 PATCH /chamados/4/atribuicao '{"tecnicoId":4}'
testar "Área diferente (REDES x SOFTWARE) -> 422"  422 PATCH /chamados/5/atribuicao '{"tecnicoId":2}'
testar "Técnico inativo -> 422"                    422 PATCH /chamados/5/atribuicao '{"tecnicoId":3}'
testar "Técnico inexistente -> 404"                404 PATCH /chamados/5/atribuicao '{"tecnicoId":999}'
testar "Chamado inexistente -> 404"                404 PATCH /chamados/999/atribuicao '{"tecnicoId":1}'
testar "Sem tecnicoId -> 400"                      400 PATCH /chamados/5/atribuicao '{}'
testar "Sem corpo -> 400"                          400 PATCH /chamados/5/atribuicao '' 
testar "Atribuir chamado já em atendimento -> 409" 409 PATCH /chamados/1/atribuicao '{"tecnicoId":4}'

echo; echo "===== CONSULTAS ====="
testar "Listar todos"                              200 GET /chamados
conferir "Chamados sem técnico aparecem"           '"tecnico":null'
testar "Filtro ?tecnicoId=1"                       200 GET "/chamados?tecnicoId=1"
conferir "Achou o chamado 3"                       '"titulo":"Rede 3"'
testar "Filtro ?status=ABERTO"                     200 GET "/chamados?status=ABERTO"
conferir "Achou o chamado 5"                       '"titulo":"Rede 5"'
testar "Filtro ?prioridade=CRITICA"                200 GET "/chamados?prioridade=CRITICA"
conferir "Achou o ERP"                             '"ERP fora do ar"'
testar "Filtro combinado sem resultado"            200 GET "/chamados?tecnicoId=4&status=ABERTO"
conferir "Coleção vazia"                           '\[\]'
testar "Status inválido -> 400"                    400 GET "/chamados?status=FECHADO"

echo; echo "===== RESOLUÇÃO ====="
testar "Resolver chamado 1"                        200 PATCH /chamados/1/resolucao '{"solucao":"Switch reiniciado."}'
conferir "RESOLVIDO"                               '"status":"RESOLVIDO"'
conferir "Solução gravada"                         '"solucao":"Switch reiniciado."'
testar "Resolver de novo -> 409"                   409 PATCH /chamados/1/resolucao '{"solucao":"De novo"}'
testar "Resolver chamado ABERTO -> 409"            409 PATCH /chamados/5/resolucao '{"solucao":"X"}'
testar "Sem solução -> 400"                        400 PATCH /chamados/2/resolucao '{"solucao":""}'
testar "Técnico 1 liberou vaga: chamado 5 -> 200"  200 PATCH /chamados/5/atribuicao '{"tecnicoId":1}'

echo; echo "===== ATUALIZAÇÃO E CANCELAMENTO ====="
testar "Atualizar chamado 7 (ABERTO)"              200 PUT /chamados/7 "$(cha 'ERP lento' SOFTWARE ALTA)"
conferir "Título novo"                             '"titulo":"ERP lento"'
conferir "Continua ABERTO"                         '"status":"ABERTO"'
testar "Atualizar chamado em atendimento -> 409"   409 PUT /chamados/2 "$(cha 'X' REDES BAIXA)"
testar "Atualizar inexistente -> 404"              404 PUT /chamados/999 "$(cha 'X' REDES BAIXA)"
testar "Cancelar chamado 6"                        200 PATCH /chamados/6/cancelamento
conferir "CANCELADO"                               '"status":"CANCELADO"'
testar "Cancelar de novo -> 409"                   409 PATCH /chamados/6/cancelamento
testar "Cancelar em atendimento -> 409"            409 PATCH /chamados/2/cancelamento
testar "Cancelar resolvido -> 409"                 409 PATCH /chamados/1/cancelamento
testar "Atribuir cancelado -> 409"                 409 PATCH /chamados/6/atribuicao '{"tecnicoId":4}'

echo; echo "===== ATUALIZAÇÃO DE TÉCNICOS ====="
testar "Inativar técnico com chamados -> 422"      422 PUT /tecnicos/1 "$(tec 'Rafael Torres' rafael@empresa.com REDES false)"
testar "Inativar técnico sem chamados -> 200"      200 PUT /tecnicos/2 "$(tec 'Paula Reis' paula@empresa.com SOFTWARE false)"
conferir "ativo false"                             '"ativo":false'
testar "Manter o próprio e-mail -> 200"            200 PUT /tecnicos/4 "$(tec 'Marcos A. Lima' marcos@empresa.com REDES true)"
testar "E-mail de outro técnico -> 409"            409 PUT /tecnicos/4 "$(tec 'Marcos' paula@empresa.com REDES true)"
testar "Método errado (DELETE) -> 405"             405 DELETE /chamados/1

resultado
