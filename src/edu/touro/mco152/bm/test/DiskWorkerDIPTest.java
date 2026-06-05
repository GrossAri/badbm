package edu.touro.mco152.bm.test;

import edu.touro.mco152.bm.DiskWorker;
import edu.touro.mco152.bm.dip.TestProgressReporter;
import org.junit.Test;
import static org.junit.Assert.*;

import edu.touro.mco152.bm.App;
import edu.touro.mco152.bm.ui.Gui;
import edu.touro.mco152.bm.ui.MainFrame;

import java.io.File;
import java.util.Properties;

public class DiskWorkerDIPTest {

    @Test
    public void testDiskWorkerRunsWithoutSwing() throws Exception {

        setupDefaultAsPerProperties();

        TestProgressReporter reporter = new TestProgressReporter();
        DiskWorker worker = new DiskWorker(reporter);

        worker.execute();
        worker.get(); // wait for completion

        assertTrue(reporter.getProgress() > 0);
    }

    /**
     * Provided setup method (paste yours here exactly)
     */
    private static void setupDefaultAsPerProperties()
    {
        /// Do the minimum of what  App.init() would do to allow to run.
        Gui.mainFrame = new MainFrame();
        App.p = new Properties();
        App.loadConfig();

        Gui.progressBar = Gui.mainFrame.getProgressBar(); //must be set or get Nullptr

        // configure the embedded DB in .jDiskMark
        System.setProperty("derby.system.home", App.APP_CACHE_DIR);

        // code from startBenchmark
        //4. create data dir reference

        // may be null when tests not run in original proj dir, so use a default area
        if (App.locationDir == null) {
            App.locationDir = new File(System.getProperty("user.home"));
        }

        App.dataDir = new File(App.locationDir.getAbsolutePath()+File.separator+App.DATADIRNAME);

        //5. remove existing test data if exist
        if (App.dataDir.exists()) {
            if (App.dataDir.delete()) {
                App.msg("removed existing data dir");
            } else {
                App.msg("unable to remove existing data dir");
            }
        }
        else
        {
            App.dataDir.mkdirs(); // create data dir if not already present
        }
    }
}