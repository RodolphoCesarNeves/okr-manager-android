# OKR Manager para Android

Aplicativo Android nativo, offline-first, para cadastro e acompanhamento de OKRs anuais.

## Recursos da versão 1.5.0

- Cadastro de OKR sempre iniciado como **Pendente**.
- Edição do nome/objetivo, processo, resultados-chave, observações, ano, área e situação.
- Situação alterável após o cadastro: Pendente, Sim (atingido) ou Não (não atingido).
- Data de cadastro exibida em cada cartão e preservada nas edições.
- Exclusão lógica (tombstone), propagada durante a sincronização.
- Dashboard com indicadores e progresso, navegação anual anterior/próximo/ano atual, filtros por área/situação e pesquisa em objetivo, processo, resultados-chave e observações.
- Cada ano apresenta somente suas OKRs e recalcula os indicadores e o progresso; a navegação permite consultar anos passados e futuros sem perder registros.
- O formulário acompanha o ano selecionado e permite cadastrar OKRs em anos futuros ou anteriores.
- Listagem ordenada por data de cadastro (mais recentes primeiro), com desempate alfabético.
- Exportação JSON com metadados de data/hora e quantidade de registros ativos.
- Mesclagem idempotente, validação de nome/situação/data e propagação de exclusões.
- Exportação e importação JSON pelo seletor de documentos Android.
- Vinculação opcional de arquivo escolhido pelo usuário, com mesclagem offline/online.
- Ícone próprio com foguete de progresso.
- Compatibilidade de leitura com JSON legado sem `createdAt` e `keyResults`.

## Dados e compatibilidade

O JSON continua em `schemaVersion: 1`; os campos `createdAt` e `keyResults` são opcionais na leitura para compatibilidade com backups anteriores. Novos registros gravam ambos. A criação sempre define `status: "Pendente"`, independentemente de valores legados ou da situação posteriormente selecionada na edição.

## Histórico de versões

- **1.5.0**: histórico anual com resumo por ano, navegação direta ao ano escolhido, agregação testável e indicadores por situação.
- **1.3.0**: ordenação por cadastro, metadados de exportação e validações adicionais na mesclagem; novos testes de idempotência e tombstones.
- **1.2.0**: cadastro pendente, edição, resultados-chave, data de cadastro e exclusão lógica.

## Compilar e testar

Requisitos: JDK 17, Gradle 8.9 e Android SDK Platform 35.

```bash
gradle --no-daemon testDebugUnitTest

gradle --no-daemon assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

O workflow `.github/workflows/android.yml` executa os testes e compila o APK em pushes, pull requests e execução manual, publicando relatórios e APK como artefatos.


## Versão 1.6.0
- Histórico anual agora compara cada ano com o ano imediatamente anterior.
- Exibe variação do total de objetivos e da taxa de conclusão em pontos percentuais (p.p.).
- Inclui testes unitários para comparação positiva e ano anterior sem registros.
