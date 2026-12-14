# Projeto alterado

Alterações aplicadas:

- Removido o recurso Aim Ombro do menu e da lógica nativa.
- Renomeado o item visual Aim Neck para Aim Legit.
- Mantida a autorização do certificado release.

Certificado release autorizado (SHA-256):
`6ad01146e936d83add99abeb8dade06619f417f3eff87238ec8bd34503425b7f`

## Compilação

1. Configure `local.properties` com o caminho do Android SDK.
2. Use Java 11 para este projeto.
3. Execute `./gradlew assembleRelease`.

A keystore está em `keystore/bernzy-release.jks` e a configuração está em `signing.properties`.
Guarde a keystore e a senha; elas são necessárias para futuras atualizações do aplicativo.

## Free Fire Normal e Max

- O seletor de jogo foi removido da tela de login. `LoginActivity` e `Initialize` aceitam e iniciam somente **Free Fire Normal** (`com.dts.freefireth`).
- O daemon inicia sempre com `currentOffsets = &FFNormal` e procura exclusivamente `com.dts.freefireth`, independentemente dos argumentos recebidos. As estruturas `FFMax` e `FFMaxInd` permanecem no código-fonte, mas não são selecionáveis pelo app.
- O fundo escuro do login e do launcher recebe partículas azuis caindo. Depois da validação da key, uma tela intermediária mostra o ícone instalado e o nome do Free Fire Normal; somente o botão **Iniciar** abre o jogo.
- Ao abrir o app, aparece uma tela de carregamento com spinner azul e mensagens alternadas de preparação/inicialização; ao terminar, ela libera a tela de login.
- Em release, a inicialização compara o SHA-256 do certificado Android com o certificado oficial e valida diretamente, via `JarFile`, as assinaturas e os digests dos arquivos do APK instalado. Assinatura ausente/diferente ou conteúdo alterado lança uma `SecurityException` fatal antes da biblioteca nativa; builds de debug ficam liberadas para desenvolvimento.
- `FFNormal` usa as constantes do header fornecido, preservado em `app/src/main/jni/src/OffsetsFFNormal.h`.
- Campos que o header Normal não informa ficam zerados e suas rotinas são bloqueadas nessa variante: marca/teleporte do mapa, leituras de arma/inventário/munição, leitura de mira da arma, controle de movimento PC e alteração de velocidade. Não foram preenchidos com valores Max presumidos.
- O dump fornecido está em `reference/ShadowDump_Normal.zip`. `bklkill_bin.h` foi regenerado a partir do executável `BKLKILL` ARM64 recém-compilado, pois é esse payload que o JNI grava no `memfd` e o aplicativo executa.

Validações realizadas: comparação dos offsets Max com o ZIP original, sintaxe do header C++, manifesto XML, `assembleRelease` e verificação dos arquivos assinados do APK com o certificado esperado. O APK release **1.2.1 (versionCode 37)** foi verificado com `apksigner` e contém os bytes exatos do daemon ARM64 compilado. O teste em aparelho não foi realizado.
- O launcher segue a referência visual: marca `Bernzy` azul e `Modz` branca, uma única ficha do Free Fire Normal, chips de versão/ARM64, pacote e status instalado; o botão azul **INICIAR** fica na ficha. Não há Max nem seção Auto Dumper.
- O card não é clicável: somente o botão **Iniciar** abre o jogo. No rodapé, o símbolo de casa padrão é sólido e branco, apenas decorativo.
