/**
 *  HybridServer
 *  Copyright (C) 2025 Miguel Reboiro-Jato
 *  
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *  
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *  
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package es.uvigo.esei.dai.hybridserver;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Launcher {
  public static void main(String[] args) {
    final int exitCode = run(args);
    if (exitCode != 0)
      System.exit(exitCode);
  }

  static int run(String[] args) {
    if (args.length > 1) {
      printUsage();
      return 2;
    }

    final HybridServer server;

    if (args.length == 0) {
      server = new HybridServer();
    } else {
      try (Reader reader = Files.newBufferedReader(Path.of(args[0]), StandardCharsets.UTF_8)) {
        final Configuration configuration = new XMLConfigurationLoader().load(reader);
        server = new HybridServer(configuration);
      } catch (IOException | IllegalArgumentException e) {
        System.err.println("Could not load configuration file '" + args[0] + "': " + e.getMessage());
        return 1;
      } catch (Exception e) {
        System.err.println("Invalid XML configuration in '" + args[0] + "': " + e.getMessage());
        return 1;
      }
    }

    Runtime.getRuntime().addShutdownHook(new Thread(server::close));
    server.start();
    return 0;
  }

  private static void printUsage() {
    System.err.println("Usage: java es.uvigo.esei.dai.hybridserver.Launcher [configuration.xml]");
  }
}
