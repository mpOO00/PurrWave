param(
    [Parameter(Mandatory)][string]$Master,
    [Parameter(Mandatory)][string]$OutputDirectory,
    [ValidatePattern('^[a-zA-Z0-9_-]+$')][string]$Name = 'purrwave'
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$directory = [IO.Directory]::CreateDirectory($ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutputDirectory))
$source = [Drawing.Image]::FromFile((Resolve-Path -LiteralPath $Master).Path)

function Export-Png([int]$Size) {
    $bitmap = [Drawing.Bitmap]::new($Size, $Size, [Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $stream = [IO.MemoryStream]::new()
    try {
        $graphics = [Drawing.Graphics]::FromImage($bitmap)
        try {
            $graphics.CompositingMode = [Drawing.Drawing2D.CompositingMode]::SourceCopy
            $graphics.InterpolationMode = [Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
            $graphics.PixelOffsetMode = [Drawing.Drawing2D.PixelOffsetMode]::HighQuality
            $graphics.DrawImage($source, 0, 0, $Size, $Size)
        } finally { $graphics.Dispose() }
        $bitmap.Save($stream, [Drawing.Imaging.ImageFormat]::Png)
        return ,$stream.ToArray()
    } finally {
        $stream.Dispose()
        $bitmap.Dispose()
    }
}

function Write-BigEndian([IO.BinaryWriter]$Writer, [int]$Value) {
    $Writer.Write([Net.IPAddress]::HostToNetworkOrder($Value))
}

try {
    if ($source.Width -ne $source.Height -or $source.Width -lt 512) {
        throw 'Use a square master image at least 512 pixels wide.'
    }
    $icoSizes = @(16, 24, 32, 48, 64, 128, 256)
    $icnsSizes = [ordered]@{ icp4 = 16; icp5 = 32; icp6 = 64; ic07 = 128; ic08 = 256; ic09 = 512 }
    $pngs = @{}
    foreach ($size in ($icoSizes + @($icnsSizes.Values) | Sort-Object -Unique)) {
        $pngs[$size] = Export-Png $size
    }
    [IO.File]::WriteAllBytes((Join-Path $directory.FullName "$Name.png"), $pngs[512])

    $ico = [IO.BinaryWriter]::new([IO.File]::Create((Join-Path $directory.FullName "$Name.ico")))
    try {
        $ico.Write([uint16]0)
        $ico.Write([uint16]1)
        $ico.Write([uint16]$icoSizes.Count)
        $offset = 6 + 16 * $icoSizes.Count
        foreach ($size in $icoSizes) {
            $side = [byte]($size % 256)
            $ico.Write([byte[]]@($side, $side, 0, 0))
            $ico.Write([uint16]1)
            $ico.Write([uint16]32)
            $ico.Write([int]$pngs[$size].Length)
            $ico.Write([int]$offset)
            $offset += $pngs[$size].Length
        }
        foreach ($size in $icoSizes) { $ico.Write([byte[]]$pngs[$size]) }
    } finally { $ico.Dispose() }

    $icns = [IO.BinaryWriter]::new([IO.File]::Create((Join-Path $directory.FullName "$Name.icns")))
    try {
        $icns.Write([Text.Encoding]::ASCII.GetBytes('icns'))
        $length = 8
        foreach ($size in $icnsSizes.Values) { $length += 8 + $pngs[$size].Length }
        Write-BigEndian $icns $length
        foreach ($entry in $icnsSizes.GetEnumerator()) {
            $payload = $pngs[$entry.Value]
            $icns.Write([Text.Encoding]::ASCII.GetBytes($entry.Key))
            Write-BigEndian $icns (8 + $payload.Length)
            $icns.Write([byte[]]$payload)
        }
    } finally { $icns.Dispose() }
} finally { $source.Dispose() }
