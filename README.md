# Intra Lib

Motor gráfico e de VFX compartilhado pelos mods Intra (NeoForge 1.21.1, Java 21). Extraído do RMIR / Nexus Gate.
É um mod-biblioteca: vai num jar próprio (`intralib-<versão>.jar`), e os mods que o usam declaram dependência
obrigatória dele.

- **Mod id:** `intralib` · **Pacote:** `com.intra.lib` · **Maven:** `com.intra.lib:intralib:1.2.0`
- **Lados:** os dois (os tipos de partícula são um registro sincronizado); todo o resto é só cliente.
- **Licença:** LGPL-3.0-only.

## O que a lib faz sozinha

`IntraLib` registra as partículas, e no cliente `IntraLibClient` registra os shaders (`RegisterShadersEvent`),
os provedores de partícula e o gancho `RenderPlayerEvent.Pre` da dissolução. O mod que depende dela **não**
registra nada disso.

## API

| Pacote | Classes | Para quê |
|---|---|---|
| `render` | `IntraShaders` | Programas GLSL `intralib:*` com fallback para o shader vanilla se o driver recusar (`orb`, `field`, `wormhole`, `rift`, `dissolve`, `lens`, `fragment`, `set(shader, uniform, valor)`). |
| | `IntraRenderTypes` | `ORB`, `FIELD` (aditivo), `EMISSIVE`, `RIFT`, `FRAGMENT`, `matterDissolve(textura)`. Parâmetros por instância vão na cor do vértice. |
| | `RibbonGeometry` | Geometria de energia no mundo: `arc`, `flatRing`, `columnFade`, `beam`, `billboard`, `towardCamera`. |
| | `VoxelMesh` | Malhas procedurais em grid de pixels: anéis, paredes, discos, caixas, anéis "escadinha", glows. |
| | `LensRenderer`, `SceneCopy`, `LensSupport` | Lente do espaço-tempo que refrata o frame real. Junte lentes com `big`/`small` e chame `flush(matriz, right, up)` no seu `RenderLevelStageEvent` (antes da energia). Desliga sozinha com gráfico Fabuloso ou shaderpack (Iris/Oculus). |
| | `CableRenderer` | Cabos procedurais entre dois pontos móveis: tubo quadrado ao longo de uma Bézier com caimento (`tension`), balanço e ondulação. Desenha em qualquer buffer de entidade (`RenderType.entitySolid(IntraRenderTypes.WHITE)`). *(1.2.0)* |
| | `ShaderQuads` | Quads imediatos com shader próprio na GUI/HUD (`quad`, `square`, `Blend`). |
| `fx` | `DissolveRenderer` + `DissolveSource` / `DissolveState` | Colapso convergente + shader de dissolução do corpo do jogador. Registre uma fonte com `DissolveRenderer.addSource(...)`; `samples(id)` devolve pontos deformados para soltar partículas. |
| | `DissolvePalette`, `BodyDissolveEncoder` | Cor da dissolução por instância: `IntraRenderTypes.matterDissolve(textura, paleta)` cria um render type próprio por paleta (o padrão continua ciano/branco/violeta). O encoder dissolve qualquer modelo, não só o jogador. *(1.2.0)* |
| | `CollapseField` | Matemática pura do colapso (testada). |
| | `QuantumFx` | Sistema de fragmentos quânticos (`absorb`, `emerge`, `flicker`, `stream`; `tick()` a cada tick, `render(...)` em `IntraRenderTypes.FRAGMENT`). Paleta e relógio via `configure(...)`; `withPalette(paleta, spawns)` usa outra paleta só nos fragmentos criados ali (1.2.0). |
| | `ScreenInterference` (+ `InterferenceEnvelope`) | Interferência de tela cheia (rasgos horizontais, glitch em blocos, separação RGB, scanlines) sobre o frame pronto. `pulse(intensidade, ticks)`; a lib faz o tick e desenha numa GUI layer própria (`intralib:interference`). Custo zero quando inativa. *(1.1.0)* |
| | `TunnelFx` | Núcleo que abre em pétalas + túnel em tela cheia (`drawCore`, `tunnel`, `zoomFor`, `openFor`). |
| `particle` | `IntraParticles`, `IntraParticleSpawns`, `GlowParticle` + `Spark`/`Mote`/`Shard`/`ShockRing` | Partículas aditivas `intralib:spark`, `mote`, `shard`, `shock_ring`, com helpers tipados (`spark`, `mote`, `moteTo`, `shard`, `ring`). |
| `gui` | `GuiDraw` | Desenho vetorial e pixel art: anéis, setores, discos, linhas, polígonos, painéis escalonados, glows. |
| | `RadialLayout`, `GlyphFactory` | Layout de menu radial de 8 câmaras; sigilo determinístico a partir de um id (testados). |
| | `TechButton`, `IconButton`, `TechPanel`, `BitmapIcon` | Widgets com o visual grafite/cerâmica e ícones em bitmap `'#'`. |
| `math` | `Ease`, `Colors` | `smooth`, `ramp`, `clamp01`, `easeOutCubic`, `easeOutBack`, `levels`; `argb`, `fade`, `lerpColor`, `lerpRgb`. |
| `sound` | `UiSound` | Som de interface local (`play(evento, pitch, volume)`). |

## Como depender dela

`settings.gradle` do seu mod (desenvolvimento lado a lado):

```groovy
includeBuild('../caminho/para/Intra Lib')
```

`build.gradle`:

```groovy
dependencies {
    implementation "com.intra.lib:intralib:1.2.0"
}
```

`neoforge.mods.toml`:

```toml
[[dependencies.seumod]]
    modId="intralib"
    type="required"
    versionRange="[1.0.0,)"
    ordering="AFTER"
    side="BOTH"
```

Sem composite build: `gradlew publishToMavenLocal` aqui e `mavenLocal()` nos repositórios do mod.

## Desenvolvimento

- `gradlew build`: compila, roda os testes e gera `build/libs/intralib-1.2.0.jar`.
- O AT (`META-INF/accesstransformer.cfg`) expõe a textura dos `RenderType` e `EntityRenderer.shadowRadius` para a dissolução.
- Shaders em `src/main/resources/assets/intralib/shaders/core`; os JSONs referenciam os programas como `intralib:<nome>`.
