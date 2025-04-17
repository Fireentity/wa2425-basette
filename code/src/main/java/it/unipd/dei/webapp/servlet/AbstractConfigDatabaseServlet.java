package it.unipd.dei.webapp.servlet;

import it.unipd.dei.webapp.util.CheckedFunction;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;

public class AbstractConfigDatabaseServlet extends AbstractDatabaseServlet {

    private Path configFolder;


    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        String configFilePath = config.getInitParameter("configFolder");
        if (configFilePath == null) {
            LOGGER.error("Cannot load initial configuration file configuration file.");
            throw new ServletException("Config file not specified in init parameters.");
        }

        configFolder = Paths.get(configFilePath);
    }

    public <T> T loadConfig(CheckedFunction<InputStream, T, IOException> fromJSON, String configFileName) throws IOException {
        Path configPath = configFolder.resolve(configFileName);

        // Use the ServletContext to read the JSON configuration file
        try (InputStream is = getServletContext().getResourceAsStream(configPath.toString())) {
            return fromJSON.apply(is);
        }
    }
}
