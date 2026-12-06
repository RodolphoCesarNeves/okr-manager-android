# OKR Manager para Android

Aplicativo Android nativo, offline-first, para cadastro e acompanhamento de OKRs anuais.

## Recursos da versão 1.6.0

- Cadastro de OKRs com status inicial **Pendente**.
- Edição de objetivo, processo, área, resultados-chave, observações, ano e situação.
- Data de cadastro preservada e exibida nos registros.
- Exclusão lógica propagada durante a sincronização JSON.
- Navegação entre anos passados, atual e futuros, com indicadores por ano.
- Histórico anual e comparação com o ano imediatamente anterior, incluindo variação de objetivos e conclusão em pontos percentuais.
- Filtros e pesquisa.
- Importação, exportação e vínculo opcional de arquivo JSON via Android Storage Access Framework.
- Mesclagem offline/online com regra determinística de atualização e tombstones.
- Ícone próprio com foguete.

## Compilar e testar

Requisitos: JDK 17, Gradle 8.9 e Android SDK Platform 35.

```bash
gradle --no-daemon testDebugUnitTest
gradle --no-daemon assembleDebug
```

O APK de depuração será gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Integração contínua

O workflow em `.github/workflows/android.yml` executa testes unitários e build do APK em pushes, pull requests e execução manual. Os relatórios de teste e o APK são publicados como artefatos do GitHub Actions.

## Estado da validação

Os fontes e testes unitários estão incluídos. A compilação final e a execução dos testes Android devem ser confirmadas pelo GitHub Actions após o primeiro push.
