# Implementar WindowSizeClass para Grid Adaptativo

Vou substituir o uso de `LocalConfiguration` (que causa alertas de lint) pelo padrão `WindowSizeClass` recomendado pelo Google para layouts adaptativos.

## Mudanças Propostas

### Infraestrutura de Dependências

#### [MODIFY] [libs.versions.toml](file:///C:/Users/gabri/Documents/MyProjects/Lembra/gradle/libs.versions.toml)
Adicionar a biblioteca `material3-window-size-class`.

#### [MODIFY] [build.gradle.kts](file:///C:/Users/gabri/Documents/MyProjects/Lembra/app/build.gradle.kts)
Incluir a implementação da nova biblioteca.

### Arquitetura e Fluxo de Dados

#### [MODIFY] [AppActivity.kt](file:///C:/Users/gabri/Documents/MyProjects/Lembra/app/src/main/java/com/gma/lembrae/AppActivity.kt)
Calcular o `WindowSizeClass` na raiz da Activity e passá-lo para a navegação.

#### [MODIFY] [AppNavigation.kt](file:///C:/Users/gabri/Documents/MyProjects/Lembra/app/src/main/java/com/gma/lembrae/navigation/AppNavigation.kt)
Propagar o `windowSizeClass` para a `GamesScreen`.

### UI e Utilidades

#### [MODIFY] [ScreenUtils.kt](file:///C:/Users/gabri/Documents/MyProjects/Lembra/app/src/main/java/com/gma/lembrae/ui/utils/ScreenUtils.kt)
Atualizar as funções para aceitar `WindowWidthSizeClass` e definir o número de colunas com base nas classes `Compact`, `Medium` e `Expanded`.

#### [MODIFY] [GamesScreen.kt](file:///C:/Users/gabri/Documents/MyProjects/Lembra/app/src/main/java/com/gma/lembrae/ui/games/GamesScreen.kt)
Ajustar a tela para receber o parâmetro e passá-lo para a função de utilidade.

## Plano de Verificação

### Testes Manuais
- Verificar se o grid se ajusta corretamente ao girar a tela (Portrait vs Landscape).
- Verificar se o layout permanece funcional em diferentes tamanhos de dispositivos no Preview.
