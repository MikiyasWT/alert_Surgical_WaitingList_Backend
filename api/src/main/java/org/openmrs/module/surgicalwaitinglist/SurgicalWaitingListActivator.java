package org.openmrs.module.surgicalwaitinglist;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.openmrs.module.BaseModuleActivator;

/**
 * Called by OpenMRS when the module starts and stops.
 * The log lines show up in /var/log/openmrs/openmrs.log on the Bahmni server.
 */
public class SurgicalWaitingListActivator extends BaseModuleActivator {

    private final Log log = LogFactory.getLog(getClass());

    @Override
    public void started() {
        log.info("Surgical Waiting List module started");
    }

    @Override
    public void stopped() {
        log.info("Surgical Waiting List module stopped");
    }
}
