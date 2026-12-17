/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package eapli.aisafe;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * the application settings.
 *
 * @author Paulo Gandra Sousa
 */
public class AppSettings {
	private static final Logger LOGGER = LoggerFactory.getLogger(AppSettings.class);

	private static final String PROPERTIES_RESOURCE = "application.properties";
	private static final String REPOSITORY_FACTORY_KEY = "persistence.repositoryFactory";
	private static final String UI_MENU_LAYOUT_KEY = "ui.menu.layout";
	private static final String PERSISTENCE_UNIT_KEY = "persistence.persistenceUnit";
	private static final String SCHEMA_GENERATION_KEY = "jakarta.persistence.schema-generation.database.action";
	private static final String SERVER_APP_LISTEN_IP = "server.app.listen.ip";
	private static final String SERVER_APP_SEND_IP = "server.app.send.ip";
	private static final String SERVER_APP_LISTEN_PORT = "server.app.listen.port";
	private static final String SERVER_APP_SEND_PORT = "server.app.send.port";
	private static final String REMOTE_LOGGING_SERVER_LISTEN_IP = "remote.logging.server.listen.ip";
	private static final String REMOTE_LOGGING_SERVER_SEND_IP = "remote.logging.server.send.ip";
	private static final String REMOTE_LOGGING_SERVER_LISTEN_PORT = "remote.logging.server.listen.port";
	private static final String REMOTE_LOGGING_SERVER_SEND_PORT = "remote.logging.server.send.port";
	private static final String SIMULATOR_PATH_KEY = "simulator.path";
	private static final String REMOTE_LOGGING_HTTP_PORT = "remote.logging.server.http.port";

	private final Properties applicationProperties = new Properties();

	public AppSettings() {
		loadProperties();
	}

	private void loadProperties() {
		try (var propertiesStream = this.getClass().getClassLoader().getResourceAsStream(PROPERTIES_RESOURCE)) {
			if (propertiesStream == null) {
				throw new FileNotFoundException(
						"property file '" + PROPERTIES_RESOURCE + "' not found in the classpath");
			}
			this.applicationProperties.load(propertiesStream);
		} catch (final IOException exio) {
			setDefaultProperties();

			LOGGER.warn("Loading default properties", exio);
		}
	}

	private void setDefaultProperties() {
		this.applicationProperties.setProperty(REPOSITORY_FACTORY_KEY,
				"eapli.aisafe.persistence.impl.jpa.JpaRepositoryFactory");
		this.applicationProperties.setProperty(UI_MENU_LAYOUT_KEY, "horizontal");
		this.applicationProperties.setProperty(PERSISTENCE_UNIT_KEY, "eapli.aisafe");
	}

	public Boolean isMenuLayoutHorizontal() {
		return "horizontal".equalsIgnoreCase(this.applicationProperties.getProperty(UI_MENU_LAYOUT_KEY));
	}

	public String getPersistenceUnitName() {
		return this.applicationProperties.getProperty(PERSISTENCE_UNIT_KEY);
	}

	public String getRepositoryFactory() {
		return this.applicationProperties.getProperty(REPOSITORY_FACTORY_KEY);
	}

	public String getServerAppListenIp() {
		return this.applicationProperties.getProperty(SERVER_APP_LISTEN_IP, "0.0.0.0");
	}

	public String getServerAppSendIp() {
		return this.applicationProperties.getProperty(SERVER_APP_SEND_IP, "localhost");
	}

	public int getServerAppListenPort() {
		return Integer.parseInt(this.applicationProperties.getProperty(SERVER_APP_LISTEN_PORT, "2223"));
	}

	public int getServerAppSendPort() {
		return Integer.parseInt(this.applicationProperties.getProperty(SERVER_APP_SEND_PORT, "10499"));
	}

	public String getRemoteLoggingServerListenIp() {
		return this.applicationProperties.getProperty(REMOTE_LOGGING_SERVER_LISTEN_IP, "0.0.0.0");
	}

	public String getRemoteLoggingServerSendIp() {
		return this.applicationProperties.getProperty(REMOTE_LOGGING_SERVER_SEND_IP, "localhost");
	}

	public int getRemoteLoggingServerListenPort() {
		return Integer.parseInt(this.applicationProperties.getProperty(REMOTE_LOGGING_SERVER_LISTEN_PORT, "2223"));
	}

	public int getRemoteLoggingServerSendPort() {
		return Integer.parseInt(this.applicationProperties.getProperty(REMOTE_LOGGING_SERVER_SEND_PORT, "10572"));
	}

	public String getSimulatorPath() {
		return this.applicationProperties.getProperty(SIMULATOR_PATH_KEY, "/root/sem4pi2526-sem4pi2526_2dj1/simulator/flight_sim/build/flight_sim");
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map getExtendedPersistenceProperties() {
		final Map ret = new HashMap();
		ret.put(SCHEMA_GENERATION_KEY, this.applicationProperties.getProperty(SCHEMA_GENERATION_KEY));
		return ret;
	}

	public String getProperty(final String prop) {
		return this.applicationProperties.getProperty(prop);
	}

	public int getRemoteLoggingHttpPort() {
		return Integer.parseInt(this.applicationProperties.getProperty(REMOTE_LOGGING_HTTP_PORT, "2229"));
	}
}
