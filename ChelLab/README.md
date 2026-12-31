# ChelLab

Open **Open.html** for a self-contained offline Ronaszn sample from chelstats.app. No install required.

For live searches, install a JDK 17+ with java on your PATH. Double-click **Start Windows.cmd** or **Start Mac.command**, or run `java Live.java` from this directory. If a browser doesn't open, use the local address printed in the terminal. Leave the terminal running and press Ctrl+C to stop.

The initial report is a snapshot. Enter an exact Gen 5 club name and look for the Live badge. The Java launcher serves only this page and forwards club searches to chelstats.app via localhost. Networks requiring an HTTPS proxy may need JVM https.proxyHost and https.proxyPort settings.

Select scores for individual games or names for recent appearances. Click column headings to sort. Member rates use skater games. Recent totals cover up to five regular-season games and group appearances by case-insensitive username. RP is the most recent available value in that window. Guests may appear only in Recent.

To add a member stat, add a heading and API field name to views in Open.html. The sample is a reduced snapshot, so include the new field there too if you want offline values. No parent files or external libraries are used.
