package galaxyspace.core.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import galaxyspace.GalaxySpace;
import galaxyspace.core.configs.GSConfigCore;

public class GSThreadVersionCheck implements Runnable
{
    public static final String RELEASES_PAGE_URL = "https://github.com/Max-Haswell/Galaxy-Space/releases";
    private static final String RELEASES_API_URL = "https://api.github.com/repos/Max-Haswell/Galaxy-Space/releases/latest";
    private static final int CONNECTION_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 5000;
    private static final Pattern RELEASE_TAG_PATTERN = Pattern.compile("\"tag_name\"\\s*:\\s*\"v?(\\d+)\\.(\\d+)\\.(\\d+)\"");

    public static final GSThreadVersionCheck INSTANCE = new GSThreadVersionCheck();

    public static volatile boolean newversion;
    public static volatile String latestVersion = "";

    public static void startCheck()
    {
        if (!GSConfigCore.enableCheckVersion)
        {
            return;
        }

        Thread thread = new Thread(INSTANCE, "Galaxy Space Version Check");
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void run()
    {
        if (!GSConfigCore.enableCheckVersion)
        {
            return;
        }

        newversion = false;
        try
        {
            ReleaseVersion latest = fetchLatestVersion();
            latestVersion = latest.toString();
            newversion = latest.isNewerThan(GalaxySpace.major_version, GalaxySpace.minor_version, GalaxySpace.build_version);

            if (newversion)
            {
                GalaxySpace.info("A new Galaxy Space version is available: v" + latestVersion + " (" + RELEASES_PAGE_URL + ")");
            }
        }
        catch (Exception e)
        {
            // A failed request is not an update and must not be reported as version 0.0.0.
            GalaxySpace.debug("Galaxy Space update check was skipped: " + e.getMessage());
        }
    }

    private ReleaseVersion fetchLatestVersion() throws IOException
    {
        HttpURLConnection connection = null;
        try
        {
            connection = (HttpURLConnection) new URL(RELEASES_API_URL).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(CONNECTION_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setUseCaches(false);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("User-Agent", "GalaxySpace/" + GalaxySpace.VERSION);

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK)
            {
                throw new IOException("GitHub releases API returned HTTP " + responseCode);
            }

            StringBuilder response = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)))
            {
                String line;
                while ((line = reader.readLine()) != null)
                {
                    response.append(line);
                }
            }

            Matcher matcher = RELEASE_TAG_PATTERN.matcher(response);
            if (!matcher.find())
            {
                throw new IOException("Latest Galaxy Space release tag was not found in the API response");
            }

            return new ReleaseVersion(
                    Integer.parseInt(matcher.group(1)),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)));
        }
        finally
        {
            if (connection != null)
            {
                connection.disconnect();
            }
        }
    }

    private static final class ReleaseVersion
    {
        private final int major;
        private final int minor;
        private final int build;

        private ReleaseVersion(int major, int minor, int build)
        {
            this.major = major;
            this.minor = minor;
            this.build = build;
        }

        private boolean isNewerThan(int currentMajor, int currentMinor, int currentBuild)
        {
            if (this.major != currentMajor)
            {
                return this.major > currentMajor;
            }
            if (this.minor != currentMinor)
            {
                return this.minor > currentMinor;
            }
            return this.build > currentBuild;
        }

        @Override
        public String toString()
        {
            return this.major + "." + this.minor + "." + this.build;
        }
    }
}
