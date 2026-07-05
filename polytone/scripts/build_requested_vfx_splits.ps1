$ErrorActionPreference = "Stop"

$WorkspaceRoot = Split-Path $PSScriptRoot -Parent
$Source = (Get-ChildItem -LiteralPath $WorkspaceRoot -Directory | Where-Object {
  (Test-Path -LiteralPath (Join-Path $_.FullName "respackopts.json5")) -and
  (Test-Path -LiteralPath (Join-Path $_.FullName "pack.mcmeta"))
} | Select-Object -First 1).FullName
$ResultRoot = (Get-ChildItem -LiteralPath $WorkspaceRoot -Directory | Where-Object {
  (Test-Path -LiteralPath (Join-Path $_.FullName "vfx-plus-split-packs")) -and
  ((Test-Path -LiteralPath (Join-Path $_.FullName "white-outline-blocks-only")) -or
   (Test-Path -LiteralPath (Join-Path $_.FullName "vfx-plus-split-packs\VFX+ Patch - Fireflies.zip")))
} | Select-Object -First 1).FullName
if (-not $ResultRoot) {
  $ResultRoot = (Get-ChildItem -LiteralPath $WorkspaceRoot -Directory | Where-Object {
    Test-Path -LiteralPath (Join-Path $_.FullName "vfx-plus-split-packs")
  } | Select-Object -Last 1).FullName
}
$OutRoot = Join-Path $ResultRoot "vfx-plus-split-packs"
$InstanceRoot = "C:\Users\godbless\AppData\Roaming\ElyPrismLauncher\instances\1.21.1\minecraft\resourcepacks"

if (-not $Source) { throw "Could not find source resource pack folder." }
if (-not $OutRoot) { throw "Could not find output folder." }

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$Specs = @(
  @{
    Name = "VFX+ Patch - Crop Bone Meal"
    Desc = "VFX+ split: crop and bone meal sparkle"
    Blocks = @()
    Custom = @("minecraft:happy_villager")
    VanillaParticles = @("happy_villager")
    ParticleModifiers = @()
    WholeDirs = @()
    ExtraFiles = @()
  },
  @{
    Name = "VFX+ Patch - Torches Lamps Glow"
    Desc = "VFX+ split: torches, lanterns and lamps glow"
    Blocks = @("davidparticles:torches", "davidparticles:lantern_particles", "davidparticles:redstone_lamp", "davidparticles:copper_bulbs")
    Custom = @()
    VanillaParticles = @()
    ParticleModifiers = @()
    WholeDirs = @()
    ExtraFiles = @()
  },
  @{
    Name = "VFX+ Patch - Leaves"
    Desc = "VFX+ split: falling leaves and leaf break particles"
    Blocks = @()
    Custom = @("minecraft:cherry_leaves", "minecraft:pale_oak_leaves", "minecraft:tinted_leaves")
    VanillaParticles = @("cherry_leaves", "pale_oak_leaves", "tinted_leaves")
    ParticleModifiers = @()
    WholeDirs = @("assets/leaves", "assets/break_particles")
    ExtraFiles = @(
      "assets/davidparticles/polytone/colormaps/colormap_grass.json",
      "assets/davidparticles/polytone/colormaps/colormap_grass.png",
      "assets/davidparticles/polytone/colormaps/colormap_foliage_acacia.json",
      "assets/davidparticles/polytone/colormaps/colormap_foliage_acacia.png",
      "assets/davidparticles/polytone/colormaps/grass_and_foliage/colormap_foliage_oak.json",
      "assets/davidparticles/polytone/colormaps/grass_and_foliage/colormap_foliage_oak.png"
    )
  },
  @{
    Name = "VFX+ Patch - Cave Swamp Dust"
    Desc = "VFX+ split: cavedust and swamp dust without fog"
    Blocks = @("davidparticles:cavedust")
    Custom = @("davidparticles:swamp_dust")
    VanillaParticles = @()
    ParticleModifiers = @()
    WholeDirs = @()
    ExtraFiles = @()
    MakeSwampDustBlock = $true
  },
  @{
    Name = "VFX+ Patch - Water"
    Desc = "VFX+ split: water splashes, foam, kelp, caustics and underwater dust"
    Blocks = @("davidparticles:water_checker", "davidparticles:water_bottom_checker", "davidparticles:kelp")
    Custom = @("minecraft:underwater", "minecraft:splash")
    VanillaParticles = @("underwater")
    ParticleModifiers = @("minecraft:dripping_water")
    WholeDirs = @("assets/water_splash")
    ExtraFiles = @(
      "assets/davidparticles/polytone/colormaps/rain/rain_colormap.json",
      "assets/davidparticles/polytone/colormaps/rain/rain_colormap.png"
    )
    RemoveParticleEmitters = @{
      "assets/davidparticles/polytone/custom_particles/water_under_check.json" = @("davidparticles:underwater_lightrays")
    }
  },
  @{
    Name = "VFX+ Patch - Lava"
    Desc = "VFX+ split: lava surface, flames and bubbles without lava fog"
    Blocks = @("davidparticles:lava")
    Custom = @("minecraft:lava")
    VanillaParticles = @("lava")
    ParticleModifiers = @()
    WholeDirs = @()
    ExtraFiles = @()
    RemoveFogEmitters = @("assets/davidparticles/polytone/block_modifiers/lava.json")
  },
  @{
    Name = "VFX+ Patch - Glowing Blocks"
    Desc = "VFX+ split: glowing blocks glow and dust"
    Blocks = @(
      "davidparticles:froglight_glow",
      "davidparticles:glowstone",
      "davidparticles:jack_o_lantern",
      "davidparticles:magma_block",
      "davidparticles:redstone_block",
      "davidparticles:sea_lantern",
      "davidparticles:shroomlight_glow",
      "davidparticles:amethyst_particles",
      "davidparticles:open_eyeblossom",
      "davidparticles:sculk"
    )
    Custom = @()
    VanillaParticles = @()
    ParticleModifiers = @()
    WholeDirs = @()
    ExtraFiles = @(
      "assets/minecraft/models/block/glowstone.json",
      "assets/minecraft/models/block/jack_o_lantern.json",
      "assets/minecraft/models/block/magma_block.json",
      "assets/minecraft/models/block/redstone_block.json",
      "assets/minecraft/models/block/sea_lantern.json",
      "assets/minecraft/models/block/shroomlight.json",
      "assets/minecraft/models/block/ochre_froglight.json",
      "assets/minecraft/models/block/ochre_froglight_horizontal.json",
      "assets/minecraft/models/block/verdant_froglight.json",
      "assets/minecraft/models/block/verdant_froglight_horizontal.json",
      "assets/minecraft/models/block/pearlescent_froglight.json",
      "assets/minecraft/models/block/pearlescent_froglight_horizontal.json",
      "assets/minecraft/textures/block/creaking_heart_awake_e.png",
      "assets/minecraft/textures/block/creaking_heart_top_awake_e.png",
      "assets/minecraft/optifine/emissive.properties"
    )
  },
  @{
    Name = "VFX+ Patch - Nether"
    Desc = "VFX+ split: Nether portal, spores, soul particles and fire without fog"
    Blocks = @(
      "davidparticles:nether_portal",
      "davidparticles:crimson_spores",
      "davidparticles:soul_sand",
      "davidparticles:soul_sand_souls",
      "davidparticles:fire"
    )
    Custom = @("minecraft:crimson_spore", "minecraft:warped_spore", "minecraft:flame", "minecraft:soul_fire_flame", "minecraft:portal")
    VanillaParticles = @("crimson_spore", "flame", "soul_fire_flame", "portal")
    ParticleModifiers = @()
    WholeDirs = @()
    ExtraFiles = @()
  },
  @{
    Name = "VFX+ Patch - End"
    Desc = "VFX+ split: End dust, end portal and end frame effects without fog"
    Blocks = @("davidparticles:end_dust", "davidparticles:end_frame", "davidparticles:end_portal")
    Custom = @()
    VanillaParticles = @("dragon_breath")
    ParticleModifiers = @()
    WholeDirs = @()
    ExtraFiles = @("assets/minecraft/textures/environment/end_sky.png")
  },
  @{
    Name = "VFX+ Patch - Vanilla Particle Overrides"
    Desc = "VFX+ split: generic vanilla particle overrides"
    Blocks = @()
    Custom = @(
      "minecraft:ash",
      "minecraft:white_ash",
      "minecraft:campfire_cosy_smoke",
      "minecraft:campfire_signal_smoke",
      "minecraft:dragon_breath",
      "minecraft:large_smoke",
      "minecraft:smoke",
      "minecraft:poof"
    )
    VanillaParticles = @("dragon_breath", "large_smoke", "smoke", "poof")
    ParticleModifiers = @()
    WholeDirs = @()
    ExtraFiles = @()
  }
)

function Split-Id([string]$id, [string]$defaultNamespace = "minecraft") {
  if ($id -match "^([^:]+):(.+)$") {
    return @($Matches[1], $Matches[2])
  }
  return @($defaultNamespace, $id)
}

function New-PackMeta([string]$dir, [string]$desc) {
  $meta = @{
    pack = @{
      pack_format = 15
      description = $desc
      supported_formats = @{
        min_inclusive = 15
        max_inclusive = 99
      }
    }
  } | ConvertTo-Json -Depth 10
  Set-Content -LiteralPath (Join-Path $dir "pack.mcmeta") -Value $meta -Encoding UTF8
  Copy-Item -LiteralPath (Join-Path $Source "pack.png") -Destination (Join-Path $dir "pack.png") -Force
}

function Build-Pack($spec) {
  $dest = Join-Path $OutRoot $spec.Name
  if (Test-Path -LiteralPath $dest) {
    Remove-Item -LiteralPath $dest -Recurse -Force
  }
  New-Item -ItemType Directory -Force -Path $dest | Out-Null
  New-PackMeta $dest $spec.Desc

  $script:seen = @{}
  $script:customQueue = New-Object System.Collections.Generic.Queue[string]
  $script:particleQueue = New-Object System.Collections.Generic.Queue[string]
  $script:modelQueue = New-Object System.Collections.Generic.Queue[string]
  $script:colormapQueue = New-Object System.Collections.Generic.Queue[string]

  function Add-RelFile([string]$rel) {
    $rel = $rel.Replace("\", "/")
    if ($rel -match "\.rpo$") { return }
    $name = [IO.Path]::GetFileName($rel)
    if ($name -match "(?i)fog|mist") { return }
    if ($script:seen.ContainsKey("file:$rel")) { return }
    $src = Join-Path $Source ($rel.Replace("/", "\"))
    if (-not (Test-Path -LiteralPath $src)) { return }
    $target = Join-Path $dest ($rel.Replace("/", "\"))
    New-Item -ItemType Directory -Force -Path ([IO.Path]::GetDirectoryName($target)) | Out-Null
    Copy-Item -LiteralPath $src -Destination $target -Force
    $script:seen["file:$rel"] = $true
  }

  function Add-WholeDir([string]$relDir) {
    $srcDir = Join-Path $Source ($relDir.Replace("/", "\"))
    if (-not (Test-Path -LiteralPath $srcDir)) { return }
    Get-ChildItem -LiteralPath $srcDir -Recurse -File | ForEach-Object {
      $rel = $_.FullName.Substring($Source.Length + 1).Replace("\", "/")
      Add-RelFile $rel
    }
  }

  function Queue-Custom([string]$id) {
    if ([string]::IsNullOrWhiteSpace($id)) { return }
    if ($id -notmatch "^[a-z0-9_.-]+:[a-z0-9_./-]+$") { return }
    if ($script:seen.ContainsKey("custom:$id")) { return }
    if ($id -match "(?i)fog|mist|firefly") { return }
    $script:seen["custom:$id"] = $true
    $script:customQueue.Enqueue($id)
  }

  function Queue-Particle([string]$id) {
    if ([string]::IsNullOrWhiteSpace($id)) { return }
    if ($id -notmatch "^[a-z0-9_.-]+:[a-z0-9_./-]+$") { return }
    if ($script:seen.ContainsKey("particle:$id")) { return }
    if ($id -match "(?i)fog|mist|firefly") { return }
    $script:seen["particle:$id"] = $true
    $script:particleQueue.Enqueue($id)
  }

  function Queue-Model([string]$id) {
    if ([string]::IsNullOrWhiteSpace($id)) { return }
    if ($id -notmatch "^[a-z0-9_.-]+:[a-z0-9_./-]+$") { return }
    if ($script:seen.ContainsKey("model:$id")) { return }
    $script:seen["model:$id"] = $true
    $script:modelQueue.Enqueue($id)
  }

  function Queue-Colormap([string]$id) {
    if ([string]::IsNullOrWhiteSpace($id)) { return }
    if ($id -notmatch "^[a-z0-9_.-]+:[a-z0-9_./-]+$") { return }
    if ($id -match "^minecraft:") { return }
    if ($id -match "(?i)fog|mist") { return }
    if ($script:seen.ContainsKey("colormap:$id")) { return }
    $script:seen["colormap:$id"] = $true
    $script:colormapQueue.Enqueue($id)
  }

  function Queue-Texture([string]$id) {
    if ([string]::IsNullOrWhiteSpace($id)) { return }
    if ($id -notmatch "^[a-z0-9_.-]+:[a-z0-9_./-]+$") { return }
    $parts = Split-Id $id
    $ns = $parts[0]
    $path = $parts[1]
    if ($path -match "^(particle|block|entity|environment|misc)/") {
      Add-RelFile "assets/$ns/textures/$path.png"
      Add-RelFile "assets/$ns/textures/$path.png.mcmeta"
      return
    }
    foreach ($prefix in @("textures/particle", "textures/block", "textures/entity", "textures/environment", "textures/misc")) {
      Add-RelFile "assets/$ns/$prefix/$path.png"
      Add-RelFile "assets/$ns/$prefix/$path.png.mcmeta"
    }
  }

  function Scan-Text([string]$text) {
    [regex]::Matches($text, '"particle"\s*:\s*"([^"]+)"') | ForEach-Object { Queue-Custom $_.Groups[1].Value }
    [regex]::Matches($text, '"model"\s*:\s*"([^"]+)"') | ForEach-Object { Queue-Model $_.Groups[1].Value }
    [regex]::Matches($text, '"colormap"\s*:\s*"([^"]+)"') | ForEach-Object { Queue-Colormap $_.Groups[1].Value }
    [regex]::Matches($text, '"textures"\s*:\s*\[([\s\S]*?)\]') | ForEach-Object {
      [regex]::Matches($_.Groups[1].Value, '"([^"]+)"') | ForEach-Object { Queue-Texture $_.Groups[1].Value }
    }
    [regex]::Matches($text, '"[^"]+"\s*:\s*"([a-z0-9_.-]+:[a-z0-9_./-]+)"') | ForEach-Object {
      $id = $_.Groups[1].Value
      if ($id -match "/") { Queue-Texture $id }
    }
  }

  function Add-BlockModifier([string]$id) {
    $parts = Split-Id $id "davidparticles"
    $ns = $parts[0]
    $path = $parts[1]
    $rel = "assets/$ns/polytone/block_modifiers/$path.json"
    Add-RelFile $rel
    $full = Join-Path $dest ($rel.Replace("/", "\"))
    if (Test-Path -LiteralPath $full) {
      Scan-Text (Get-Content -LiteralPath $full -Raw -Encoding UTF8)
    }
  }

  function Add-CustomParticle([string]$id) {
    $parts = Split-Id $id
    $ns = $parts[0]
    $path = $parts[1]
    $rel = "assets/$ns/polytone/custom_particles/$path.json"
    Add-RelFile $rel
    $full = Join-Path $dest ($rel.Replace("/", "\"))
    if (Test-Path -LiteralPath $full) {
      Scan-Text (Get-Content -LiteralPath $full -Raw -Encoding UTF8)
    }
    Queue-Particle "$ns`:$path"
  }

  function Add-ParticleDef([string]$id) {
    $parts = Split-Id $id
    $ns = $parts[0]
    $path = $parts[1]
    $rel = "assets/$ns/particles/$path.json"
    Add-RelFile $rel
    $full = Join-Path $dest ($rel.Replace("/", "\"))
    if (Test-Path -LiteralPath $full) {
      Scan-Text (Get-Content -LiteralPath $full -Raw -Encoding UTF8)
    }
  }

  function Add-ModelDef([string]$id) {
    $parts = Split-Id $id
    $ns = $parts[0]
    $path = $parts[1]
    $rel = "assets/$ns/models/$path.json"
    Add-RelFile $rel
    $full = Join-Path $dest ($rel.Replace("/", "\"))
    if (Test-Path -LiteralPath $full) {
      Scan-Text (Get-Content -LiteralPath $full -Raw -Encoding UTF8)
    }
  }

  function Add-ColormapDef([string]$id) {
    $parts = Split-Id $id
    $ns = $parts[0]
    $path = $parts[1]
    Add-RelFile "assets/$ns/polytone/colormaps/$path.json"
    Add-RelFile "assets/$ns/polytone/colormaps/$path.png"
  }

  foreach ($dir in $spec.WholeDirs) { Add-WholeDir $dir }
  foreach ($file in $spec.ExtraFiles) { Add-RelFile $file }
  foreach ($block in $spec.Blocks) { Add-BlockModifier $block }
  foreach ($custom in $spec.Custom) { Queue-Custom $custom }
  foreach ($particle in $spec.VanillaParticles) { Queue-Particle "minecraft:$particle" }
  foreach ($modifier in $spec.ParticleModifiers) {
    $parts = Split-Id $modifier
    Add-RelFile "assets/$($parts[0])/polytone/particle_modifiers/$($parts[1]).json"
  }

  while ($customQueue.Count -gt 0 -or $particleQueue.Count -gt 0 -or $modelQueue.Count -gt 0 -or $colormapQueue.Count -gt 0) {
    while ($customQueue.Count -gt 0) { Add-CustomParticle $customQueue.Dequeue() }
    while ($particleQueue.Count -gt 0) { Add-ParticleDef $particleQueue.Dequeue() }
    while ($modelQueue.Count -gt 0) { Add-ModelDef $modelQueue.Dequeue() }
    while ($colormapQueue.Count -gt 0) { Add-ColormapDef $colormapQueue.Dequeue() }
  }

  if ($spec.MakeSwampDustBlock) {
    $rel = "assets/davidparticles/polytone/block_modifiers/swamp_dust.json"
    $target = Join-Path $dest ($rel.Replace("/", "\"))
    New-Item -ItemType Directory -Force -Path ([IO.Path]::GetDirectoryName($target)) | Out-Null
    $swamp = @{
      targets = @("minecraft:grass_block", "minecraft:water", "minecraft:mud")
      particle_emitters = @(
        @{
          particle = "davidparticles:swamp_dust"
          chance = "0.015"
          x = "5 * cos((5 * TIME))"
          z = "5 * cos((5 * TIME))"
          y = "5 * cos((5 * TIME))+rand()*2.5+1"
          biomes = @("minecraft:swamp", "minecraft:mangrove_swamp", "minecraft:jungle", "minecraft:sparse_jungle", "minecraft:bamboo_jungle")
        }
      )
    } | ConvertTo-Json -Depth 10
    Set-Content -LiteralPath $target -Value $swamp -Encoding UTF8
  }

  foreach ($rel in $spec.RemoveFogEmitters) {
    $target = Join-Path $dest ($rel.Replace("/", "\"))
    if (Test-Path -LiteralPath $target) {
      $json = Get-Content -LiteralPath $target -Raw -Encoding UTF8 | ConvertFrom-Json
      if ($json.particle_emitters) {
        $json.particle_emitters = @($json.particle_emitters | Where-Object { "$($_.particle)" -notmatch "(?i)fog|mist" })
        $json | ConvertTo-Json -Depth 30 | Set-Content -LiteralPath $target -Encoding UTF8
      }
    }
  }

  if ($spec.RemoveParticleEmitters) {
    foreach ($rel in $spec.RemoveParticleEmitters.Keys) {
      $target = Join-Path $dest ($rel.Replace("/", "\"))
      if (Test-Path -LiteralPath $target) {
        $remove = @($spec.RemoveParticleEmitters[$rel])
        $json = Get-Content -LiteralPath $target -Raw -Encoding UTF8 | ConvertFrom-Json
        if ($json.particle_emitters) {
          $json.particle_emitters = @($json.particle_emitters | Where-Object { $remove -notcontains "$($_.particle)" })
          $json | ConvertTo-Json -Depth 30 | Set-Content -LiteralPath $target -Encoding UTF8
        }
      }
    }
  }

  foreach ($rel in @(
    "assets/davidparticles/models/block/fullblock_glow.json",
    "assets/davidparticles/models/block/glow_test.json"
  )) {
    $target = Join-Path $dest ($rel.Replace("/", "\"))
    if (Test-Path -LiteralPath $target) {
      $text = Get-Content -LiteralPath $target -Raw -Encoding UTF8
      $text = $text -replace '"particle"\s*:\s*"davidparticles:block/glow_test"', '"particle": "davidparticles:block/glow_test_1"'
      Set-Content -LiteralPath $target -Value $text -Encoding UTF8
    }
  }

  Get-ChildItem -LiteralPath $dest -Recurse -File -Filter "*.json" | ForEach-Object {
    $text = Get-Content -LiteralPath $_.FullName -Raw -Encoding UTF8
    $text = $text -replace '"render_type"\s*:\s*"additive_translucent"', '"render_type": "translucent"'
    Set-Content -LiteralPath $_.FullName -Value $text -Encoding UTF8
  }

  $zipPath = Join-Path $OutRoot ($spec.Name + ".zip")
  if (Test-Path -LiteralPath $zipPath) { Remove-Item -LiteralPath $zipPath -Force }
  $zip = [System.IO.Compression.ZipFile]::Open($zipPath, [System.IO.Compression.ZipArchiveMode]::Create)
  try {
    Get-ChildItem -LiteralPath $dest -Recurse -File | ForEach-Object {
      $rel = $_.FullName.Substring($dest.Length + 1).Replace("\", "/")
      [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $_.FullName, $rel, [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }
  } finally {
    $zip.Dispose()
  }
  Copy-Item -LiteralPath $zipPath -Destination (Join-Path $InstanceRoot ($spec.Name + ".zip")) -Force
  Write-Output "BUILT $($spec.Name)"
}

foreach ($spec in $Specs) {
  Build-Pack $spec
}
