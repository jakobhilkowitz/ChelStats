public class HtmlPages {

    public static String formPage(String errorMsg) {
        StringBuilder sb = new StringBuilder();

        sb.append("<!doctype html>");
        sb.append("<html><head>");
        sb.append("<meta charset='utf-8'/>");
        sb.append("<meta name='viewport' content='width=device-width, initial-scale=1'/>");
        sb.append("<title>ChelStats</title>");
        sb.append("<style>");
        sb.append("body{font-family:Arial;padding:24px;max-width:900px;margin:auto;}");
        sb.append("input{padding:10px;width:340px;}");
        sb.append("button{padding:10px 14px;margin-left:8px;}");
        sb.append(".err{color:#b00020;margin:10px 0;}");
        sb.append("</style>");
        sb.append("</head><body>");

        sb.append("<h2>ChelStats Viewer</h2>");

        if (errorMsg != null && !errorMsg.isBlank()) {
            sb.append("<div class='err'>")
                    .append(escape(errorMsg))
                    .append("</div>");
        }

        sb.append("<form action='/team' method='get'>");
        sb.append("Team name: ");
        sb.append("<input name='team' placeholder='ronaszn'/>");
        sb.append("<button type='submit'>Load</button>");
        sb.append("</form>");

        sb.append("</body></html>");

        return sb.toString();
    }


    public static String teamPage(String queryName, Team t) {
        StringBuilder sb = new StringBuilder();

        sb.append("<!doctype html><html><head>");
        sb.append("<meta charset='utf-8'/>");
        sb.append("<meta name='viewport' content='width=device-width, initial-scale=1'/>");
        sb.append("<title>ChelStats - ").append(escape(queryName)).append("</title>");
        sb.append("<style>");
        sb.append("body{font-family:Arial;padding:16px;max-width:1100px;margin:auto;}");
        sb.append("table{border-collapse:collapse;width:100%;margin-top:12px;}");
        sb.append("th,td{border:1px solid #ddd;padding:8px;text-align:left;}");
        sb.append("th{cursor:pointer;background:#f6f6f6;}");
        sb.append("tr:nth-child(even){background:#fafafa;}");
        sb.append("</style>");
        sb.append("</head><body>");

        sb.append("<a href='/'>← New search</a>");
        sb.append("<h2>Team Report</h2>");

        sb.append("<div><b>Team:</b> ").append(escape(t.getTeamName())).append("</div>");
        sb.append("<div><b>Record:</b> ").append(escape(t.getRecord())).append("</div>");
        sb.append("<div><b>Ranking Points:</b> ").append(escape(t.getRankingPoints())).append("</div>");
        sb.append("<div><b>Overall:</b> ").append(t.getOverall()).append("</div>");
        sb.append("<div><b>Last 5:</b> ")
                .append(escape(java.util.Arrays.toString(t.getLast5Records())))
                .append("</div>");

        sb.append("<h3>Players</h3>");
        sb.append("<table>");
        sb.append("<thead><tr>");
        sb.append("<th>Username</th>");
        sb.append("<th>Position</th>");
        sb.append("<th>GP</th>");
        sb.append("<th>G/GP</th>");
        sb.append("<th>A/GP</th>");
        sb.append("<th>PIM/GP</th>");
        sb.append("<th>HIT/GP</th>");
        sb.append("<th>+/-/GP</th>");
        sb.append("<th>RP</th>");
        sb.append("</tr></thead><tbody>");

        for (Player p : t.getPlayers()) {
            sb.append("<tr>");
            sb.append("<td>").append(escape(p.getName())).append("</td>");
            sb.append("<td>").append(escape(p.getPosition())).append("</td>");
            sb.append("<td>").append(escape(p.getGps())).append("</td>");
            sb.append("<td>").append(escape(p.getGoalsPerGame())).append("</td>");
            sb.append("<td>").append(escape(p.getAssistsPerGame())).append("</td>");
            sb.append("<td>").append(escape(p.getPimsPerGame())).append("</td>");
            sb.append("<td>").append(escape(p.getHitsPerGame())).append("</td>");
            sb.append("<td>").append(escape(p.getPlusMinusPerGame())).append("</td>");
            sb.append("<td>").append(escape(p.getRankPoints())).append("</td>");
            sb.append("</tr>");
        }

        sb.append("</tbody></table>");
        sb.append("</body></html>");

        return sb.toString();
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
