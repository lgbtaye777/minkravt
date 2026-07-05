param(
  [Parameter(Mandatory = $true)]
  [ValidateSet('me', 'search', 'project', 'versions', 'dependencies', 'user-projects', 'followed')]
  [string]$Action,

  [string]$Query,
  [string]$Project,
  [string]$User = 'm-fedurin',
  [string[]]$GameVersions = @('1.21.1'),
  [string[]]$Loaders = @('neoforge'),
  [int]$Limit = 10,
  [ValidateSet('relevance', 'downloads', 'follows', 'newest', 'updated')]
  [string]$Index = 'downloads'
)

$ErrorActionPreference = 'Stop'

$BaseUrl = 'https://api.modrinth.com/v2'
$UserAgent = 'Codex-dsds-workshop/1.0 (m-fedurin)'

function Get-ModrinthToken {
  $token = [Environment]::GetEnvironmentVariable('MODRINTH_TOKEN', 'Process')
  if (-not $token) {
    $token = [Environment]::GetEnvironmentVariable('MODRINTH_TOKEN', 'User')
  }
  return $token
}

function ConvertTo-UrlEncodedJson {
  param([Parameter(Mandatory = $true)]$Value)
  $json = $Value | ConvertTo-Json -Depth 20 -Compress
  return [System.Uri]::EscapeDataString($json)
}

function ConvertTo-UrlEncodedStringArray {
  param([Parameter(Mandatory = $true)][string[]]$Value)
  $escaped = $Value | ForEach-Object { '"' + $_.Replace('\', '\\').Replace('"', '\"') + '"' }
  return [System.Uri]::EscapeDataString('[' + ($escaped -join ',') + ']')
}

function ConvertTo-UrlEncodedFacetGroups {
  param([Parameter(Mandatory = $true)]$Groups)
  $encodedGroups = foreach ($group in $Groups) {
    $encodedItems = foreach ($item in $group) {
      '"' + $item.Replace('\', '\\').Replace('"', '\"') + '"'
    }
    '[' + ($encodedItems -join ',') + ']'
  }
  return [System.Uri]::EscapeDataString('[' + ($encodedGroups -join ',') + ']')
}

function Invoke-Modrinth {
  param(
    [Parameter(Mandatory = $true)][string]$Path,
    [ValidateSet('GET', 'POST')][string]$Method = 'GET',
    $Body = $null,
    [switch]$RequireAuth
  )

  $headers = @{ 'User-Agent' = $UserAgent }
  $token = Get-ModrinthToken
  if ($token) {
    $headers.Authorization = $token
  } elseif ($RequireAuth) {
    throw 'MODRINTH_TOKEN is not set in the process or user environment.'
  }

  $uri = if ($Path.StartsWith('http')) { $Path } else { "$BaseUrl$Path" }

  if ($null -ne $Body) {
    $json = $Body | ConvertTo-Json -Depth 20
    return Invoke-RestMethod -Method $Method -Uri $uri -Headers $headers -ContentType 'application/json' -Body $json
  }

  return Invoke-RestMethod -Method $Method -Uri $uri -Headers $headers
}

switch ($Action) {
  'me' {
    Invoke-Modrinth -Path '/user' -RequireAuth |
      Select-Object id, username, name, created
  }

  'search' {
    if (-not $Query) {
      throw 'Use -Query for search.'
    }

    $facets = @()
    $facets += ,@('project_type:mod')
    $facets += ,($Loaders | ForEach-Object { "categories:$_" })
    $facets += ,($GameVersions | ForEach-Object { "versions:$_" })
    $facetParam = ConvertTo-UrlEncodedFacetGroups $facets
    $queryParam = [System.Uri]::EscapeDataString($Query)
    Invoke-Modrinth -Path "/search?query=$queryParam&facets=$facetParam&index=$Index&limit=$Limit" |
      Select-Object -ExpandProperty hits |
      Select-Object title, slug, project_id, author, downloads, follows, client_side, server_side, date_modified
  }

  'project' {
    if (-not $Project) {
      throw 'Use -Project with a project slug or id.'
    }
    Invoke-Modrinth -Path "/project/$Project" |
      Select-Object id, slug, title, project_type, client_side, server_side, downloads, followers, license, source_url, wiki_url, discord_url
  }

  'versions' {
    if (-not $Project) {
      throw 'Use -Project with a project slug or id.'
    }
    $loadersParam = ConvertTo-UrlEncodedStringArray $Loaders
    $gameVersionsParam = ConvertTo-UrlEncodedStringArray $GameVersions
    $items = Invoke-Modrinth -Path "/project/$Project/version?loaders=$loadersParam&game_versions=$gameVersionsParam"
    $items |
      Select-Object name, version_number, version_type, date_published, downloads, loaders, game_versions, id
  }

  'dependencies' {
    if (-not $Project) {
      throw 'Use -Project with a project slug or id.'
    }
    Invoke-Modrinth -Path "/project/$Project/dependencies"
  }

  'user-projects' {
    $items = Invoke-Modrinth -Path "/user/$User/projects" -RequireAuth
    $items |
      Select-Object id, slug, title, project_type, status, downloads, followers, updated
  }

  'followed' {
    $items = Invoke-Modrinth -Path "/user/$User/follows" -RequireAuth
    $items |
      Select-Object id, slug, title, project_type, downloads, followers, updated
  }
}
