package com.findit.findit.config;

import java.io.File;
import java.net.InetSocketAddress;
import java.net.Socket;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.stereotype.Component;

@Component
public class LocalPostgresBootstrapper implements BeanFactoryPostProcessor {

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        ensurePostgresRunning();
    }

    public static synchronized void ensurePostgresRunning() {
        if (isPortOpen("127.0.0.1", 5432)) {
            return;
        }
        File projectDir = new File(System.getProperty("user.dir"));
        File pgCtl = new File(projectDir, ".postgres/pgsql/bin/pg_ctl.exe");
        File dataDir = new File(projectDir, ".postgres/data");
        File logFile = new File(projectDir, ".postgres/postgres.log");

        if (pgCtl.exists() && new File(dataDir, "PG_VERSION").exists()) {
            try {
                System.out.println("[FindIT] Menyalakan server PostgreSQL lokal otomatis di localhost:5432...");
                ProcessBuilder pb = new ProcessBuilder(
                        pgCtl.getAbsolutePath(),
                        "-D", dataDir.getAbsolutePath(),
                        "-l", logFile.getAbsolutePath(),
                        "-o", "-p 5432",
                        "-w", "start"
                );
                pb.redirectErrorStream(true);
                Process proc = pb.start();
                proc.waitFor();
            } catch (Exception e) {
                System.err.println("[FindIT] Gagal menyalakan PostgreSQL otomatis: " + e.getMessage());
            }
        }
    }

    private static boolean isPortOpen(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 600);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
