# Referência visual mobile

Origem autorizada: `yayayyayyay/cuidacao`.

Arquivos preservados: `index.html`, `style.css` e `script.js`.

Esta cópia é mantida como referência de design e organização de telas. Ela não é carregada diretamente no APK nesta primeira integração porque seu JavaScript implementa autenticação e dados de demonstração via localStorage, enquanto o app funcional utiliza a API One Health. Conectar os dois sem mapear formulários e eventos criaria telas visualmente coerentes, mas com operações simuladas ou quebradas.

A primeira versão executável usa a interface funcional One Health. O redesenho progressivo utilizará esta referência, conectando cada tela ao comportamento real da API e mantendo a camada visual separada dos serviços.