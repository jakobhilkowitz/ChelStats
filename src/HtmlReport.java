import java.io.BufferedWriter;
import java.io.FileWriter;
import java.nio.file.Path;
import java.util.List;

public class HtmlReport {

    public static Path writeTeamReport(Team team) throws Exception {
        String fileName = "chelstats_" + safeFileName(team.getTeamName()) + ".html";
        Path out = Path.of(fileName).toAbsolutePath();

        try (BufferedWriter w = new BufferedWriter(new FileWriter(out.toFile(), false))) {
            w.write(buildHtml(team));
        }

        return out;
    }

    private static String safeFileName(String s) {
        if (s == null || s.isBlank()) return "team";
        return s.replaceAll("[^a-zA-Z0-9\\-_]+", "_");
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String buildHtml(Team team) {
        StringBuilder sb = new StringBuilder();

        sb.append("""
<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8"/>
<meta name="viewport" content="width=device-width, initial-scale=1"/>
<title>ChelStats Report</title>
<style>
    body { font-family: Arial, sans-serif; padding: 16px; }
    .meta { margin-bottom: 12px; }
    .meta div { margin: 4px 0; }
    input { padding: 8px; width: 320px; max-width: 100%; }
    table { border-collapse: collapse; width: 100%; margin-top: 12px; }
    th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
    th { cursor: pointer; background: #f6f6f6; user-select: none; }
    tr:nth-child(even) { background: #fafafa; }
    .small { color: #666; font-size: 12px; }
</style>
</head>
<body>
<h2>ChelStats Team Report</h2>

<div class="meta">
  <div><b>Team:</b> "" + esc(team.getTeamName()) + ""</div>
  <div><b>Record:</b> "" + esc(team.getRecord()) + ""</div>
  <div><b>Club ID:</b> "" + esc(team.getClubId()) + "</div>
  <div><b>Ranking Points:</b> "" + esc(team.getRankingPoints()) + ""</div>
  <div><b>Overall:</b> "" + team.getOverall() + ""</div>
  <div><b>Last 5 (GF-GA):</b> "" + esc(java.util.Arrays.toString(team.getLast5Records())) + ""</div>
</div>

<label>
  Search players:
  <input id="search" placeholder="type a username or position..."/>
</label>
<div class="small">Tip: Click column headers to sort.</div>

<table id="tbl">
  <thead>
    <tr>
      <th data-col="0">Username</th>
      <th data-col="1">Position</th>
      <th data-col="2">GP</th>
      <th data-col="3">G/GP</th>
      <th data-col="4">A/GP</th>
      <th data-col="5">PIM/GP</th>
      <th data-col="6">HIT/GP</th>
      <th data-col="7">+/-/GP</th>
      <th data-col="8">RP</th>
    </tr>
  </thead>
  <tbody>
""");

        for (Player p : team.getPlayers()) {
            sb.append("    <tr>\n");
            sb.append("      <td>").append(esc(p.getName())).append("</td>\n");
            sb.append("      <td>").append(esc(p.getPosition())).append("</td>\n");
            sb.append("      <td>").append(esc(p.getGps())).append("</td>\n");
            sb.append("      <td>").append(esc(p.getGoalsPerGame())).append("</td>\n");
            sb.append("      <td>").append(esc(p.getAssistsPerGame())).append("</td>\n");
            sb.append("      <td>").append(esc(p.getPimsPerGame())).append("</td>\n");
            sb.append("      <td>").append(esc(p.getHitsPerGame())).append("</td>\n");
            sb.append("      <td>").append(esc(p.getPlusMinusPerGame())).append("</td>\n");
            sb.append("      <td>").append(esc(p.getRankPoints())).append("</td>\n");
            sb.append("    </tr>\n");
        }

        sb.append("""
  </tbody>
</table>

<script>
const search = document.getElementById('search');
const table = document.getElementById('tbl');
let sortDir = {}; // col -> 1 or -1

search.addEventListener('input', () => {
  const q = search.value.toLowerCase();
  for (const row of table.tBodies[0].rows) {
    const text = row.innerText.toLowerCase();
    row.style.display = text.includes(q) ? '' : 'none';
  }
});

function parseCell(v) {
  // numeric if possible
  const num = Number(v);
  return Number.isFinite(num) && v.trim() !== '' ? num : v.toLowerCase();
}

for (const th of table.tHead.rows[0].cells) {
  th.addEventListener('click', () => {
    const col = Number(th.dataset.col);
    sortDir[col] = (sortDir[col] || 1) * -1;

    const rows = Array.from(table.tBodies[0].rows);
    rows.sort((a, b) => {
      const av = parseCell(a.cells[col].innerText);
      const bv = parseCell(b.cells[col].innerText);
      if (av < bv) return -1 * sortDir[col];
      if (av > bv) return  1 * sortDir[col];
      return 0;
    });

    for (const r of rows) table.tBodies[0].appendChild(r);
  });
}
</script>

</body>
</html>
""");

        return sb.toString();
    }
}
