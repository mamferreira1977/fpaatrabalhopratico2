TANGO - PROJETO CORRIGIDO

Correções realizadas:
1. A leitura dos arquivos de entrada foi corrigida.
   Agora funciona pela pasta entrada/, por src/main/resources/entrada/ e também quando o projeto for empacotado em JAR.

2. Foi criada a pasta src/main/resources/entrada com todos os arquivos .txt.
   Isso evita o erro: Arquivo não encontrado.

3. O build.gradle foi ajustado:
   - mainClass = org.tango.Main
   - Java 17
   - UTF-8
   - standardInput = System.in para permitir digitar a opção no Gradle.

4. A classe Tabuleiro foi revisada:
   - leitura robusta dos arquivos;
   - tratamento de caminhos;
   - suporte a =, ×, X, x e *;
   - suporte opcional a restrições horizontais e verticais no formato H linha coluna tipo / V linha coluna tipo;
   - fechamento correto de arquivos com try-with-resources.

5. A classe Restricao foi revisada para normalizar restrições de oposição.

6. Os arquivos de entrada foram revisados e testados.

Como executar no IntelliJ:
- Abra o projeto pela pasta raiz.
- Aguarde o Gradle carregar.
- Execute a classe org.tango.Main.

Como executar no terminal:
./gradlew run

Opções testadas:
1 a 7 carregam corretamente e encontram solução.
