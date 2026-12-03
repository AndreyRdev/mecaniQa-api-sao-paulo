#!/usr/bin/env bash
# Roteiro de testes da API MecâniQA pós-migração (Spring Data JPA + MySQL).
# Uso:  ./testes-curl.sh            (API em http://localhost:8080)
#       BASE=http://host:porta ./testes-curl.sh
# Pressupõe banco VAZIO (ids começam em 1). Para recomeçar: DROP DATABASE mecaniqa;
BASE="${BASE:-http://localhost:8080}"
H='Content-Type: application/json'

req() { # req "<título>" METODO caminho [json]
  echo; echo "### $1"
  if [ -n "$4" ]; then
    curl -s -w '\n-> HTTP %{http_code}\n' -X "$2" "$BASE$3" -H "$H" -d "$4"
  else
    curl -s -w '\n-> HTTP %{http_code}\n' -X "$2" "$BASE$3"
  fi
}

echo "================ CAMINHO FELIZ ================"
req "Cliente: criar (201)"        POST /api/clientes '{"nome":"João Silva","cpfCnpj":"123.456.789-09","email":"joao@email.com","telefone":"77999990000","endereco":"Rua A, 10","cidade":"Vitória da Conquista","estado":"BA","cep":"45000-000"}'
req "Veículo: criar (201)"        POST /api/veiculos '{"idCliente":1,"placa":"ABC1D23","marcaModelo":"Fiat Uno","ano":2015,"cor":"Prata","quilometragem":80000}'
req "Peça: cadastrar (201)"       POST /api/pecas/cadastrar '{"nome":"Filtro de óleo","fornecedorMarca":"Bosch","quantidadeEstoque":15,"codigoDeBarras":"7891234567890","precoCusto":20.5,"precoVenda":39.9,"cor":"Preto","categoriaPeca":"MOTOR"}'
req "Serviço: cadastrar (201)"    POST /api/servicos/cadastrar '{"nomeServico":"Troca de óleo","tempoEstimadoMinutos":45,"custoTabelado":150.0}'
req "OS: criar com serviço (201)" POST /api/ordensServico '{"idCliente":1,"idVeiculo":1,"idsServicos":[1],"descricaoProblema":"Barulho na suspensão","valorTotal":150.0}'
req "Pedido de peças: criar (201)" POST /api/pedidoPecas '{"numeroOrdemServico":1,"fornecedor":"Auto Peças Bahia"}'
req "Item: adicionar ao pedido (201)" POST /api/pedidoPecas/1/itens '{"idPeca":1,"quantidade":2,"precoUnitario":39.9}'

req "Cliente: listar (200)"       GET  /api/clientes
req "Cliente: buscar (200, quantidadeVeiculos=1)" GET /api/clientes/1
req "Veículo: listar por cliente (200)" GET '/api/veiculos?idCliente=1'
req "Peça: listar (200)"          GET  /api/pecas
req "Serviço: listar (200)"       GET  /api/servicos
req "OS: buscar (200, idsServicos=[1])" GET /api/ordensServico/1
req "OS: listar por status (200)" GET  /api/ordensServico/status/ABERTO
req "Pedido: buscar (200, valorTotal=79.8)" GET /api/pedidoPecas/1

req "Cliente: atualizar (200)"    PUT  /api/clientes/1 '{"nome":"João da Silva","cpfCnpj":"123.456.789-09","email":"joao@novo.com","telefone":"77988880000","cidade":"Vitória da Conquista","estado":"BA"}'
req "Peça: atualizar (200)"       PUT  /api/pecas/1 '{"quantidadeEstoque":25,"precoCusto":21.0,"precoVenda":42.0}'
req "Serviço: atualizar (200)"    PUT  /api/servicos/1 '{"nomeServico":"Troca de óleo premium","tempoEstimadoMinutos":50,"custoTabelado":180.0}'
req "OS: status -> EM_EXECUCAO (200)" PUT /api/ordensServico/1/status '{"novoStatus":"EM_EXECUCAO"}'
req "OS: status -> EXECUTADO (200, dataFinalizacao preenchida)" PUT /api/ordensServico/1/status '{"novoStatus":"EXECUTADO"}'
req "Pedido: status -> ENTREGUE (200, dataEntrega preenchida)" PUT /api/pedidoPecas/1/status '{"novoStatus":"ENTREGUE"}'

echo; echo "================ ERROS (handler global) ================"
req "404 cliente inexistente"                 GET  /api/clientes/999
req "404 rota inexistente"                    GET  /api/nao-existe
req "405 método não suportado"                PATCH /api/clientes/1
req "400 JSON malformado"                     POST /api/clientes '{"nome":'
req "400 nome vazio (regra do domínio)"       POST /api/clientes '{"nome":"","cpfCnpj":"111"}'
req "409 CPF duplicado"                       POST /api/clientes '{"nome":"Outro","cpfCnpj":"123.456.789-09"}'
req "409 placa duplicada"                     POST /api/veiculos '{"idCliente":1,"placa":"ABC1D23","marcaModelo":"Gol","ano":2010}'
req "404 OS com cliente inexistente"          POST /api/ordensServico '{"idCliente":999,"idVeiculo":1,"descricaoProblema":"x"}'
req "400 OS sem descrição"                    POST /api/ordensServico '{"idCliente":1,"idVeiculo":1,"descricaoProblema":" "}'
req "404 OS com serviço inexistente"          POST /api/ordensServico '{"idCliente":1,"idVeiculo":1,"idsServicos":[999],"descricaoProblema":"x"}'
req "400 status inexistente no path"          GET  /api/ordensServico/status/INVALIDO
req "400 novoStatus ausente"                  PUT  /api/ordensServico/1/status '{}'
req "409 item em pedido já ENTREGUE"          POST /api/pedidoPecas/1/itens '{"idPeca":1,"quantidade":1,"precoUnitario":10}'
req "400 item com quantidade 0"               POST /api/pedidoPecas/1/itens '{"idPeca":1,"quantidade":0,"precoUnitario":10}'
req "409 apagar cliente que tem veículo"      DELETE /api/clientes/1
req "409 apagar serviço vinculado a uma OS"   DELETE /api/servicos/1

echo; echo "================ LIMPEZA (ordem respeita as FKs) ================"
req "OS: deletar (204, cascade apaga pedido e itens)" DELETE /api/ordensServico/1
req "Pedido de peças já não existe (404)"     GET  /api/pedidoPecas/1
req "Serviço: deletar (204)"                  DELETE /api/servicos/1
req "Peça: deletar (204)"                     DELETE /api/pecas/1
req "Veículo: deletar (204)"                  DELETE /api/veiculos/1
req "Cliente: deletar (204)"                  DELETE /api/clientes/1
