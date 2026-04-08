# language: pt
@compatibilidade @apis-publicas
Funcionalidade: Compatibilidade de contrato entre APIs de usuários
  Como time de qualidade
  Quero validar que respostas de APIs distintas (ou recursos equivalentes) respeitam um contrato mínimo
  Para reduzir regressões em integrações e clientes

  # JSONPlaceholder e DummyJSON expõem usuário na raiz de /users/{id}
  Cenário: Contrato mínimo entre JSONPlaceholder e DummyJSON para recurso usuário
    Dado a API base "jsonplaceholder"
    E a API base "dummyjson"
    Quando consulto o usuário de id 1 em "jsonplaceholder" com caminho JSON ""
    E consulto o usuário de id 1 em "dummyjson" com caminho JSON ""
    Então ambas as respostas devem expor os campos de contrato "id, email"
    E os tipos dos campos de contrato devem ser compatíveis: id numérico e email texto

  Cenário: Mesma API — dois usuários devem manter a mesma forma de payload
    Dado a API base "jsonplaceholder"
    Quando obtenho o usuário id 1 e o usuário id 2 em "jsonplaceholder"
    Então a estrutura de chaves de primeiro nível deve ser idêntica entre as duas respostas
