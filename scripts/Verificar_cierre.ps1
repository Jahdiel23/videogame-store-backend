param([string]$BaseUrl = 'http://localhost:8081', [string]$Email = 'jahdiel@gmail.com')
$ErrorActionPreference = 'Stop'
function Request([string]$Method, [string]$Path, $Body = $null, [string]$Token = '') {
    $argsHttp = @{ Uri = $BaseUrl + $Path; Method = $Method; UseBasicParsing = $true; ErrorAction = 'Stop' }
    if ($Token) { $argsHttp.Headers = @{ Authorization = 'Bearer ' + $Token } }
    if ($null -ne $Body) {
        $argsHttp.ContentType = 'application/json; charset=utf-8'
        $argsHttp.Body = [System.Text.Encoding]::UTF8.GetBytes(($Body | ConvertTo-Json -Depth 20 -Compress))
    }
    try {
        $result = Invoke-WebRequest @argsHttp
        return @{ Code = [int]$result.StatusCode; Text = $result.Content }
    } catch {
        if ($null -eq $_.Exception.Response) { throw }
        $code = [int]$_.Exception.Response.StatusCode
        $bodyText = $_.ErrorDetails.Message
        if (!$bodyText) {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            try { $bodyText = $reader.ReadToEnd() } finally { $reader.Dispose() }
        }
        return @{ Code = $code; Text = $bodyText }
    }
}
function Expect($Result, [int]$Code, [string]$Label) {
    if ($Result.Code -ne $Code) { throw "$Label esperaba $Code pero recibio $($Result.Code): $($Result.Text)" }
    Write-Host "OK $Code - $Label"
}
try {
    foreach ($path in @('/consoles','/videogames','/clients','/purchases','/saludo')) {
        Expect (Request 'GET' $path) 401 "Sin token $path"
    }
    Expect (Request 'GET' '/consoles' $null 'invalid') 401 'JWT invalido'
    Expect (Request 'POST' '/auth/login' @{ correoElectronico = $Email; password = 'wrong-password-for-negative-test' }) 401 'Login incorrecto'
    Expect (Request 'POST' '/auth/login' @{ correoElectronico = $Email }) 400 'Login incompleto'
    $password = [System.Net.NetworkCredential]::new('', (Read-Host "Contrasena de la APLICACION para $Email" -AsSecureString)).Password
    $login = Request 'POST' '/auth/login' @{ correoElectronico = $Email; password = $password }
    Expect $login 200 'Login correcto'
    $token = ($login.Text | ConvertFrom-Json).token
    if (!$token) { throw 'No se recibio token.' }
    foreach ($path in @('/consoles','/videogames','/clients','/purchases','/saludo')) {
        Expect (Request 'GET' $path $null $token) 200 "Con token $path"
    }
    Expect (Request 'POST' '/clients' @{} $token) 400 'Datos de cliente invalidos'
    Expect (Request 'POST' '/purchases' @{ clientId = '2'; paymentMethod = 'CASH'; items = @() } $token) 400 'Compra sin detalles'
    $specResult = Request 'GET' '/v3/api-docs'
    Expect $specResult 200 'OpenAPI publico'
    $spec = $specResult.Text | ConvertFrom-Json
    if ($spec.info.title -ne 'Videogame Store API' -or $spec.components.securitySchemes.bearerAuth.scheme -ne 'bearer') {
        throw 'Falta el titulo de la API o el esquema bearerAuth.'
    }
    foreach ($path in @('/consoles','/videogames','/clients','/purchases')) {
        $operations = $spec.paths.PSObject.Properties[$path].Value
        if (!$operations) { throw "Falta $path en OpenAPI." }
        foreach ($operation in $operations.PSObject.Properties) {
            $value = $operation.Value
            if (!$value.summary) { throw "Falta descripcion de $($operation.Name) $path" }
            if (!$value.responses.PSObject.Properties['401'] -or !$value.responses.PSObject.Properties['403']) {
                throw "Faltan codigos 401/403 en $($operation.Name) $path"
            }
            if ($operation.Name -eq 'post' -and !$value.requestBody.content.'application/json'.examples) {
                throw "Falta ejemplo JSON de POST $path"
            }
        }
    }
    foreach ($path in @('/consoles/{id}','/videogames/{id}','/clients/{id}')) {
        if (!$spec.paths.PSObject.Properties[$path].Value.put.requestBody.content.'application/json'.examples) {
            throw "Falta ejemplo JSON de PUT $path"
        }
    }
    if ($spec.security -and @($spec.security).Count -gt 0) {
        throw 'El login esta heredando seguridad global. Revisa OpenApiConfig.'
    }
    Write-Host 'OK - Swagger incluye esquema JWT, descripciones, codigos y ejemplos JSON.'
    Write-Host 'CIERRE HTTP CORRECTO. Este script no crea ni modifica registros.'
    exit 0
} catch {
    Write-Error $_
    exit 1
} finally {
    $password = $null
    $token = $null
}
