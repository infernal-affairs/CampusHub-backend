# md2doc.ps1 v2 - Markdown to Word with REAL tables
# All Chinese uses [char] codes to avoid PS encoding issues
$ErrorActionPreference = 'Stop'

$mdPath   = 'e:\JavaHnist\CampusHub-backend\thesis_draft.md'
$outPath  = 'e:\JavaHnist\CampusHub-backend\thesis_output.docx'

$fS = [char]0x5B8B + [char]0x4F53   # SongTi
$fH = [char]0x9ED1 + [char]0x4F53   # HeiTi
$kwDi = [char]0x7B2C; $kwZh = [char]0x7AE0
$kwZY = [char]0x6458 + [char]0x3000 + [char]0x3000 + [char]0x8981
$kwZX = [char]0x81F4 + [char]0x8C22
$kwCK = [char]0x53C2 + [char]0x8003 + [char]0x6587 + [char]0x732E
$kwZJ = [char]0x603B + [char]0x7ED3 + [char]0x4E0E + [char]0x5C55 + [char]0x671B
$kwB  = [char]0x8868; $kwT = [char]0x56FE

$lines = [System.IO.File]::ReadAllLines($mdPath, [System.Text.Encoding]::UTF8)
$total = $lines.Count
Write-Host "Read $total lines"

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0  # suppress all dialogs

try {
    $doc = $word.Documents.Add()
    $sel = $word.Selection
    $doc.PageSetup.TopMargin    = $word.CentimetersToPoints(2.54)
    $doc.PageSetup.BottomMargin = $word.CentimetersToPoints(2.54)
    $doc.PageSetup.LeftMargin   = $word.CentimetersToPoints(3.17)
    $doc.PageSetup.RightMargin  = $word.CentimetersToPoints(3.17)

    # ===== Helper Functions =====
    function Reset-Fmt {
        try { $sel.Style = $doc.Styles.Item(-1) } catch {}
        $sel.Font.Name = $fS; $sel.Font.NameAscii = "Times New Roman"
        $sel.Font.Size = 12; $sel.Font.Bold = $false; $sel.Font.Italic = $false; $sel.Font.Color = 0
        $sel.ParagraphFormat.Alignment = 0
        $sel.ParagraphFormat.FirstLineIndent = $word.CentimetersToPoints(0.74)
        $sel.ParagraphFormat.LeftIndent = 0
        $sel.ParagraphFormat.SpaceBefore = 0; $sel.ParagraphFormat.SpaceAfter = 0
        $sel.ParagraphFormat.LineSpacingRule = 5; $sel.ParagraphFormat.LineSpacing = 18
    }
    function WH1($t) {
        $sel.Font.Name=$fH; $sel.Font.NameAscii="Times New Roman"; $sel.Font.Size=18; $sel.Font.Bold=$true
        $sel.ParagraphFormat.Alignment=1; $sel.ParagraphFormat.FirstLineIndent=0; $sel.ParagraphFormat.LeftIndent=0
        $sel.ParagraphFormat.SpaceBefore=12; $sel.ParagraphFormat.SpaceAfter=12
        $sel.TypeText($t); $sel.TypeParagraph(); Reset-Fmt
    }
    function WH2($t) {
        $sel.Font.Name=$fH; $sel.Font.NameAscii="Times New Roman"; $sel.Font.Size=15; $sel.Font.Bold=$true
        $sel.ParagraphFormat.Alignment=0; $sel.ParagraphFormat.FirstLineIndent=0; $sel.ParagraphFormat.LeftIndent=0
        $sel.ParagraphFormat.SpaceBefore=8; $sel.ParagraphFormat.SpaceAfter=4
        $sel.TypeText($t); $sel.TypeParagraph(); Reset-Fmt
    }
    function WH3($t) {
        $sel.Font.Name=$fH; $sel.Font.NameAscii="Times New Roman"; $sel.Font.Size=14; $sel.Font.Bold=$true
        $sel.ParagraphFormat.Alignment=0; $sel.ParagraphFormat.FirstLineIndent=0; $sel.ParagraphFormat.LeftIndent=0
        $sel.ParagraphFormat.SpaceBefore=6; $sel.ParagraphFormat.SpaceAfter=3
        $sel.TypeText($t); $sel.TypeParagraph(); Reset-Fmt
    }
    function WBody($t) { Reset-Fmt; $sel.TypeText($t); $sel.TypeParagraph() }
    function WCap($t) {
        $sel.Font.Name=$fH; $sel.Font.NameAscii="Times New Roman"; $sel.Font.Size=12; $sel.Font.Bold=$true
        $sel.ParagraphFormat.Alignment=1; $sel.ParagraphFormat.FirstLineIndent=0; $sel.ParagraphFormat.LeftIndent=0
        $sel.ParagraphFormat.SpaceBefore=6; $sel.ParagraphFormat.SpaceAfter=3
        $sel.TypeText($t); $sel.TypeParagraph(); Reset-Fmt
    }
    function WCode($t) {
        $sel.Font.Name="Consolas"; $sel.Font.NameAscii="Consolas"; $sel.Font.Size=9; $sel.Font.Bold=$false
        $sel.ParagraphFormat.Alignment=0; $sel.ParagraphFormat.FirstLineIndent=0
        $sel.ParagraphFormat.LeftIndent=$word.CentimetersToPoints(1.0)
        $sel.ParagraphFormat.SpaceBefore=0; $sel.ParagraphFormat.SpaceAfter=0
        $sel.TypeText($t); $sel.TypeParagraph(); $sel.ParagraphFormat.LeftIndent=0
    }
    function WRef($t) {
        $sel.Font.Name=$fS; $sel.Font.NameAscii="Times New Roman"; $sel.Font.Size=10.5; $sel.Font.Bold=$false
        $sel.ParagraphFormat.Alignment=0; $sel.ParagraphFormat.FirstLineIndent=0; $sel.ParagraphFormat.LeftIndent=0
        $sel.ParagraphFormat.SpaceBefore=0; $sel.ParagraphFormat.SpaceAfter=2
        $sel.TypeText($t); $sel.TypeParagraph()
    }

    # ===== Word Table Creator =====
    function New-WTable {
        param([string[]]$headers, [System.Collections.ArrayList]$rows)
        $nR = $rows.Count + 1; $nC = $headers.Count
        if ($nR -lt 2 -or $nC -lt 1) { return }
        $tbl = $doc.Tables.Add($sel.Range, $nR, $nC)
        $tbl.Borders.Enable = $true
        $tbl.Range.Font.Name = $fS
        $tbl.Range.Font.NameAscii = "Times New Roman"
        $tbl.Range.Font.Size = 10.5
        $tbl.Range.ParagraphFormat.Alignment = 0
        $tbl.Range.ParagraphFormat.FirstLineIndent = 0
        $tbl.Range.ParagraphFormat.LineSpacingRule = 0
        # Header
        for ($c = 0; $c -lt $nC; $c++) {
            $cell = $tbl.Cell(1, $c+1)
            $cell.Range.Text = $headers[$c]
            $cell.Range.Font.Bold = $true
            $cell.Range.ParagraphFormat.Alignment = 1
        }
        # Data
        for ($r = 0; $r -lt $rows.Count; $r++) {
            $rd = $rows[$r]
            for ($c = 0; $c -lt $nC -and $c -lt $rd.Count; $c++) {
                $tbl.Cell($r+2, $c+1).Range.Text = $rd[$c]
            }
        }
        $null = $tbl.AutoFitBehavior(2)  # wdAutoFitWindow
        # Move past table
        $null = $sel.EndKey(6); $sel.TypeParagraph()
        Reset-Fmt
    }

    # ===== Collect list items starting from index, return items + new index =====
    function Collect-Items([int]$startIdx) {
        $items = [System.Collections.ArrayList]::new()
        $cats  = [System.Collections.ArrayList]::new()  # category headers
        $j = $startIdx
        while ($j -lt $total) {
            $ln = $lines[$j].Trim()
            if ($ln.Length -eq 0) { $j++; continue }
            if ($ln -match '^-\s+(.+)$') {
                $null = $items.Add($Matches[1].Trim())
                $null = $cats.Add($script:curCat)
                $j++; continue
            }
            if ($ln -match '^(\d+)\.\s+(.+)$') {
                $null = $items.Add($ln)
                $null = $cats.Add($script:curCat)
                $j++; continue
            }
            # Category header like "xxx:" at end
            if ($ln -match '^[^-#*\d].+[:\uFF1A]\s*$' -and $ln -notmatch '^\*\*') {
                $script:curCat = $ln -replace '[:\uFF1A]\s*$', ''
                $j++; continue
            }
            break  # non-list line
        }
        return @{ Items=$items; Cats=$cats; NextIdx=$j }
    }

    # ===== Parse items into table rows based on content pattern =====
    function Parse-TestCase([System.Collections.ArrayList]$items) {
        $hdr = @(([char]0x7F16+[char]0x53F7), ([char]0x6D4B+[char]0x8BD5+[char]0x7528+[char]0x4F8B), ([char]0x9884+[char]0x671F+[char]0x7ED3+[char]0x679C), ([char]0x7ED3+[char]0x679C))
        $rows = [System.Collections.ArrayList]::new()
        foreach ($it in $items) {
            $parts = $it -split ' \u2192 '  # split by →
            if ($parts.Count -ge 3) {
                $first = $parts[0] -replace '\*\*(.+?)\*\*','$1'
                $sp = $first.IndexOf(' ')
                if ($sp -gt 0) {
                    $null = $rows.Add(@($first.Substring(0,$sp), $first.Substring($sp+1).Trim(), $parts[1].Trim(), $parts[2].Trim()))
                } else {
                    $null = $rows.Add(@($first, '', $parts[1].Trim(), $parts[2].Trim()))
                }
            }
        }
        return @{ Headers=$hdr; Rows=$rows }
    }

    function Parse-FieldTable([System.Collections.ArrayList]$items) {
        $hdr = @(([char]0x5B57+[char]0x6BB5+[char]0x540D), ([char]0x6570+[char]0x636E+[char]0x7C7B+[char]0x578B), ([char]0x8BF4+[char]0x660E))
        $rows = [System.Collections.ArrayList]::new()
        foreach ($it in $items) {
            $clean = $it -replace '\*\*(.+?)\*\*','$1'
            if ($clean -match '^(.+?)\uFF08(.+?)\uFF09[:\uFF1A]\s*(.+)$') {
                $null = $rows.Add(@($Matches[1].Trim(), $Matches[2].Trim(), $Matches[3].Trim()))
            } elseif ($clean -match '^(.+?)\((.+?)\)[:\uFF1A]\s*(.+)$') {
                $null = $rows.Add(@($Matches[1].Trim(), $Matches[2].Trim(), $Matches[3].Trim()))
            } else {
                $null = $rows.Add(@($clean, '', ''))
            }
        }
        return @{ Headers=$hdr; Rows=$rows }
    }

    function Parse-KVTable([System.Collections.ArrayList]$items) {
        # Generic key:value 2-column table
        $rows = [System.Collections.ArrayList]::new()
        foreach ($it in $items) {
            $clean = $it -replace '\*\*(.+?)\*\*','$1'
            $sepIdx = $clean.IndexOf([char]0xFF1A)
            if ($sepIdx -lt 0) { $sepIdx = $clean.IndexOf(':') }
            if ($sepIdx -gt 0) {
                $null = $rows.Add(@($clean.Substring(0,$sepIdx).Trim(), $clean.Substring($sepIdx+1).Trim()))
            } else {
                $null = $rows.Add(@($clean, ''))
            }
        }
        return @{ Rows=$rows }
    }

    function Parse-NumberedTable([System.Collections.ArrayList]$items) {
        $rows = [System.Collections.ArrayList]::new()
        foreach ($it in $items) {
            if ($it -match '^\d+\.\s+(.+)$') {
                $content = $Matches[1]
                $sepIdx = $content.IndexOf([char]0xFF1A)
                if ($sepIdx -lt 0) { $sepIdx = $content.IndexOf(':') }
                if ($sepIdx -gt 0) {
                    $null = $rows.Add(@($content.Substring(0,$sepIdx).Trim(), $content.Substring($sepIdx+1).Trim()))
                } else {
                    $null = $rows.Add(@($content, ''))
                }
            }
        }
        return @{ Rows=$rows }
    }

    function Parse-TechTable([System.Collections.ArrayList]$items, [System.Collections.ArrayList]$cats) {
        $hdr = @(([char]0x7C7B+[char]0x522B), ([char]0x6280+[char]0x672F), ([char]0x7528+[char]0x9014))
        $rows = [System.Collections.ArrayList]::new()
        for ($k = 0; $k -lt $items.Count; $k++) {
            $clean = $items[$k] -replace '\*\*(.+?)\*\*','$1'
            $cat = if ($cats -and $k -lt $cats.Count -and $cats[$k]) { $cats[$k] } else { '' }
            $sepIdx = $clean.IndexOf([char]0xFF1A)
            if ($sepIdx -lt 0) { $sepIdx = $clean.IndexOf(':') }
            if ($sepIdx -gt 0) {
                $null = $rows.Add(@($cat, $clean.Substring(0,$sepIdx).Trim(), $clean.Substring($sepIdx+1).Trim()))
            } else {
                $null = $rows.Add(@($cat, $clean, ''))
            }
        }
        # Merge duplicate category cells (show cat only on first row of group)
        $prevCat = ''
        for ($k = 0; $k -lt $rows.Count; $k++) {
            if ($rows[$k][0] -eq $prevCat) { $rows[$k][0] = '' }
            else { $prevCat = $rows[$k][0] }
        }
        return @{ Headers=$hdr; Rows=$rows }
    }

    function Parse-ApiResult([System.Collections.ArrayList]$items) {
        $hdr = @(([char]0x6D4B+[char]0x8BD5+[char]0x5957+[char]0x4EF6), ([char]0x7528+[char]0x4F8B+[char]0x6570), ([char]0x901A+[char]0x8FC7+[char]0x6570), ([char]0x901A+[char]0x8FC7+[char]0x7387))
        $rows = [System.Collections.ArrayList]::new()
        foreach ($it in $items) {
            $clean = $it -replace '\*\*(.+?)\*\*','$1'
            if ($clean -match '^(.+?)[:\uFF1A]\s*(\d+).+?(\d+).+?(\d+%.*)$') {
                $null = $rows.Add(@($Matches[1].Trim(), $Matches[2], $Matches[3], $Matches[4]))
            } elseif ($clean -match '^(.+?)[:\uFF1A]\s*(.+)$') {
                $null = $rows.Add(@($Matches[1].Trim(), $Matches[2].Trim(), '', ''))
            }
        }
        return @{ Headers=$hdr; Rows=$rows }
    }

    # ===== Main Loop (index-based for lookahead) =====
    $inCode = $false; $dashCnt = 0; $pastCover = $false
    $isRef = $false; $secCnt = 0; $script:curCat = ''
    $listCounter = 0
    $coverBuf = [System.Collections.ArrayList]::new()
    $mainTitle = ''

    for ($i = 0; $i -lt $total; $i++) {
        $raw = $lines[$i]
        if (($i+1) % 200 -eq 0) { Write-Host "  Line $($i+1) / $total ..." }

        # === Cover page collection ===
        # Capture # title before first ---
        if ($dashCnt -eq 0 -and $raw -match '^#\s+(.+)$') {
            $mainTitle = $Matches[1].Trim(); continue
        }
        if ($raw -match '^---\s*$') {
            $dashCnt++
            if ($dashCnt -eq 2) {
                # Render cover page from collected lines
                Write-Host "  Generating cover page..."
                # Top margin spacing
                for ($s = 0; $s -lt 4; $s++) {
                    $sel.ParagraphFormat.Alignment = 1; $sel.ParagraphFormat.FirstLineIndent = 0
                    $sel.Font.Size = 16; $sel.TypeParagraph()
                }
                foreach ($cl in $coverBuf) {
                    $txt = $cl.Trim()
                    if ($txt.Length -eq 0) {
                        $sel.ParagraphFormat.Alignment = 1; $sel.ParagraphFormat.FirstLineIndent = 0
                        $sel.Font.Size = 14; $sel.TypeParagraph(); continue
                    }
                    $isBold = $false
                    if ($txt -match '^\*\*(.+)\*\*$') { $txt = $Matches[1]; $isBold = $true }
                    $sel.ParagraphFormat.Alignment = 1; $sel.ParagraphFormat.FirstLineIndent = 0
                    $sel.ParagraphFormat.SpaceBefore = 3; $sel.ParagraphFormat.SpaceAfter = 3
                    $sel.Font.NameAscii = "Times New Roman"
                    if ($isBold) {
                        $sel.Font.Name = $fH; $sel.Font.Size = 26; $sel.Font.Bold = $true
                    } else {
                        $sel.Font.Name = $fS; $sel.Font.Size = 16; $sel.Font.Bold = $false
                    }
                    $sel.TypeText($txt); $sel.TypeParagraph()
                }
                # Page break after cover
                $null = $sel.InsertBreak(7); Reset-Fmt
            }
            continue
        }
        if ($dashCnt -eq 1) { $null = $coverBuf.Add($raw); continue }
        if ($dashCnt -ge 2 -and -not $pastCover) {
            if ($raw -match '^#\s') { continue }
            $pastCover = $true
        }
        if (-not $pastCover) { continue }

        # Code block
        if ($raw -match '^```') { $inCode = -not $inCode; continue }
        if ($inCode) { WCode $raw; continue }

        # HTML comment
        if ($raw -match '^<!--') { continue }

        # Empty
        if ($raw.Trim().Length -eq 0) { $listCounter = 0; continue }

        $L = $raw

        # === H1 (## ) ===
        if ($L -match '^##\s+(.+)$' -and $L -notmatch '^###') {
            $h = $Matches[1].Trim()
            $nb = $false
            if ($h.StartsWith($kwDi) -and $h.Contains($kwZh)) { $nb=$true }
            if ($h -eq $kwZY -or $h -eq 'Abstract') { $nb=$true }
            if ($h -eq $kwZX -or $h -eq $kwCK -or $h -eq $kwZJ) { $nb=$true }
            if ($h.StartsWith($kwZY.Substring(0,1))) { $nb=$true }
            if ($nb) { $secCnt++; if ($secCnt -gt 1) { $null = $sel.InsertBreak(7) } }
            $isRef = ($h -eq $kwCK)
            WH1 $h; $listCounter=0; continue
        }

        # === H2 (### ) ===
        if ($L -match '^###\s+(.+)$' -and $L -notmatch '^####') {
            WH2 ($Matches[1].Trim()); $listCounter=0; continue
        }

        # === H3 (#### ) ===
        if ($L -match '^####\s+(.+)$') {
            WH3 ($Matches[1].Trim()); $listCounter=0; continue
        }

        # === Bold line (**xxx**) - potential table caption ===
        if ($L -match '^\*\*(.+)\*\*$') {
            $cap = $Matches[1].Trim()
            $isTableCap = $cap.StartsWith($kwB)  # starts with "table"
            $isStateCap = $cap -match ([char]0x72B6+[char]0x6001+[char]0x8BF4+[char]0x660E)  # "state description"
            $isEnvCap   = $cap -match ([char]0x6D4B+[char]0x8BD5+[char]0x73AF+[char]0x5883)  # "test environment"

            if ($isTableCap -or $isStateCap -or $isEnvCap) {
                WCap $cap
                # Collect following items
                $script:curCat = ''
                $collected = Collect-Items ($i + 1)
                $items = $collected.Items
                $cats  = $collected.Cats
                $i = $collected.NextIdx - 1  # will i++ at loop end

                if ($items.Count -gt 0) {
                    $first = $items[0]
                    # Detect table type
                    if ($first -match 'TC-\d+') {
                        # Test case table
                        $parsed = Parse-TestCase $items
                        New-WTable $parsed.Headers $parsed.Rows
                    }
                    elseif ($first -match '\uFF08.+\uFF09' -and $first -match '[:\uFF1A]') {
                        # Field table or state table (has fullwidth parens + colon)
                        $parsed = Parse-FieldTable $items
                        New-WTable $parsed.Headers $parsed.Rows
                    }
                    elseif ($first -match '^\d+\.\s') {
                        # Numbered list table (like DB table list)
                        $parsed = Parse-NumberedTable $items
                        $hdr = @(([char]0x8868+[char]0x540D), ([char]0x8BF4+[char]0x660E))
                        New-WTable $hdr $parsed.Rows
                    }
                    elseif ($cats -and ($cats | Where-Object { $_ -ne '' }).Count -gt 0) {
                        # Has categories -> tech selection table
                        $parsed = Parse-TechTable $items $cats
                        New-WTable $parsed.Headers $parsed.Rows
                    }
                    elseif ($first -match '\d+.+[:\uFF1A].+\d+%') {
                        # API result table
                        $parsed = Parse-ApiResult $items
                        New-WTable $parsed.Headers $parsed.Rows
                    }
                    else {
                        # Generic 2-column KV table
                        $parsed = Parse-KVTable $items
                        $hdr = @(([char]0x7EC4+[char]0x4EF6), ([char]0x914D+[char]0x7F6E))
                        New-WTable $hdr $parsed.Rows
                    }
                }
                continue
            }
            else {
                # Regular bold text (like sub-section markers)
                $sel.Font.Bold = $true
                Reset-Fmt
                $sel.ParagraphFormat.FirstLineIndent = $word.CentimetersToPoints(0.74)
                $sel.TypeText($cap); $sel.TypeParagraph()
                $sel.Font.Bold = $false
                $listCounter = 0
                continue
            }
        }

        # === List item NOT under table caption -> numbered paragraph ===
        if ($L -match '^-\s+(.+)$') {
            $listCounter++
            $item = $Matches[1] -replace '\*\*(.+?)\*\*', '$1'
            $item = $item.Trim()
            # Write as numbered paragraph: (1) xxx
            $numText = [char]0xFF08 + "$listCounter" + [char]0xFF09 + $item
            Reset-Fmt
            $sel.ParagraphFormat.FirstLineIndent = $word.CentimetersToPoints(0.74)
            $sel.TypeText($numText); $sel.TypeParagraph()
            continue
        }

        # === Numbered list NOT under table caption ===
        if ($L -match '^(\d+)\.\s+(.+)$') {
            $num = $Matches[1]; $txt = $Matches[2].Trim()
            Reset-Fmt
            $sel.ParagraphFormat.FirstLineIndent = $word.CentimetersToPoints(0.74)
            $sel.TypeText("$num. $txt"); $sel.TypeParagraph()
            continue
        }

        # === Category header line (e.g. "xxx:") - standalone ===
        if ($L -match '^[^-#*\d/\[].+[:\uFF1A]\s*$' -and $L -notmatch '^\*\*') {
            $catText = $L.Trim()
            $sel.Font.Bold = $true
            Reset-Fmt
            $sel.ParagraphFormat.FirstLineIndent = $word.CentimetersToPoints(0.74)
            $sel.TypeText($catText); $sel.TypeParagraph()
            $sel.Font.Bold = $false
            $listCounter = 0
            continue
        }

        # === Placeholder /xxx ===
        if ($L -match '^/(.+)$') {
            $sel.Font.Color = 255; Reset-Fmt
            $sel.TypeText("[TODO] $($Matches[1].Trim())")
            $sel.TypeParagraph(); $sel.Font.Color = 0
            continue
        }

        # === Reference [n] ===
        if ($isRef -and $L -match '^\[\d+\]') { WRef $L; continue }

        # === Regular paragraph ===
        $t = $L -replace '\*\*(.+?)\*\*', '$1'
        $t = $t -replace '\*(.+?)\*', '$1'
        $t = $t -replace '`(.+?)`', '$1'
        $t = $t.TrimStart()
        if ($t.Length -gt 0) { WBody $t }
        $listCounter = 0
    }

    Write-Host "Saving to $outPath ..."
    if (Test-Path $outPath) { Remove-Item $outPath -Force }
    $doc.SaveAs([ref]$outPath, [ref]16)  # 16 = wdFormatDocumentDefault (.docx)
    $doc.Close()
    Write-Host "Done! $total lines -> $outPath"
}
catch {
    Write-Host "ERROR line $($i+1): $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "PS line: $($_.InvocationInfo.ScriptLineNumber)"
    Write-Host $_.Exception.ToString()
}
finally {
    try { $word.Quit() } catch {}
    try { [System.Runtime.Interopservices.Marshal]::ReleaseComObject($word) | Out-Null } catch {}
    [GC]::Collect()
}
