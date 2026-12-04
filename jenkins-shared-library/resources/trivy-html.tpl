<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Trivy Container Security Report</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; background-color: #f8f9fa; color: #333; }
        h1 { color: #1904da; border-bottom: 2px solid #1904da; padding-bottom: 10px; }
        h2 { color: #2c3e50; margin-top: 30px; }
        table { width: 100%; border-collapse: collapse; margin-top: 15px; background: #fff; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
        th, td { padding: 10px 12px; border: 1px solid #dee2e6; text-align: left; font-size: 13px; }
        th { background-color: #2c3e50; color: #ffffff; }
        tr:nth-child(even) { background-color: #f2f2f2; }
        .CRITICAL { background-color: #dc3545; color: white; font-weight: bold; padding: 4px 8px; border-radius: 4px; }
        .HIGH { background-color: #fd7e14; color: white; font-weight: bold; padding: 4px 8px; border-radius: 4px; }
        .MEDIUM { background-color: #ffc107; color: black; font-weight: bold; padding: 4px 8px; border-radius: 4px; }
        .LOW { background-color: #17a2b8; color: white; font-weight: bold; padding: 4px 8px; border-radius: 4px; }
        .clean { padding: 15px; background-color: #d4edda; color: #155724; border: 1px solid #c3e6cb; border-radius: 4px; }
    </style>
</head>
<body>
    <h1>Trivy Container Vulnerability Report</h1>
    {{- range . }}
    <h2>Target: {{ .Target }} ({{ .Type }})</h2>
    {{- if (eq (len .Vulnerabilities) 0) }}
    <div class="clean">No HIGH or CRITICAL vulnerabilities detected in this target.</div>
    {{- else }}
    <table>
        <thead>
            <tr>
                <th>Package</th>
                <th>Vulnerability ID</th>
                <th>Severity</th>
                <th>Installed Version</th>
                <th>Fixed Version</th>
                <th>Title</th>
            </tr>
        </thead>
        <tbody>
            {{- range .Vulnerabilities }}
            <tr>
                <td>{{ .PkgName }}</td>
                <td><a href="{{ .PrimaryURL }}" target="_blank">{{ .VulnerabilityID }}</a></td>
                <td><span class="{{ .Severity }}">{{ .Severity }}</span></td>
                <td>{{ .InstalledVersion }}</td>
                <td>{{ .FixedVersion }}</td>
                <td>{{ .Title }}</td>
            </tr>
            {{- end }}
        </tbody>
    </table>
    {{- end }}
    {{- end }}
</body>
</html>
