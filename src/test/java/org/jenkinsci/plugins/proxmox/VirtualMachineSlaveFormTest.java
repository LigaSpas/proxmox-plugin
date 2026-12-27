package org.jenkinsci.plugins.proxmox;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hudson.model.Node;
import hudson.slaves.RetentionStrategy;
import hudson.util.FormFillFailure;
import hudson.util.Secret;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class VirtualMachineSlaveFormTest {

    /** A launch method that is not the first of the list is offered, shown and saved again. */
    @Test
    void theLaunchMethodSurvivesSavingTheForm(JenkinsRule r) throws Exception {
        r.jenkins.addNode(new VirtualMachineSlave(
                "agent",
                "",
                "/home/jenkins",
                "1",
                Node.Mode.NORMAL,
                "proxmox",
                TestUtilities.createQemuGuestAgentLauncher(),
                RetentionStrategy.INSTANCE,
                Collections.emptyList(),
                "user@pam - 127.0.0.1:1",
                "",
                100,
                "clean",
                false,
                0,
                null));

        r.submit(r.createWebClient().goTo("computer/agent/configure").getFormByName("config"));

        VirtualMachineSlave saved = (VirtualMachineSlave) r.jenkins.getNode("agent");
        assertInstanceOf(QemuGuestAgentLauncher.class, saved.getDelegateLauncher());
    }

    @Test
    void anUnreachableProxmoxIsReportedInsteadOfAnEmptyList(JenkinsRule r) {
        // Nothing listens on port 1.
        Datacenter datacenter =
                new Datacenter("127.0.0.1:1", "user", "pam", Secret.fromString("password"), null, false);
        r.jenkins.clouds.add(datacenter);
        VirtualMachineSlave.DescriptorImpl descriptor =
                r.jenkins.getDescriptorByType(VirtualMachineSlave.DescriptorImpl.class);
        String description = datacenter.getDatacenterDescription();

        assertThrows(FormFillFailure.class, () -> descriptor.doFillDatacenterNodeItems(null, description));
        assertThrows(FormFillFailure.class, () -> descriptor.doFillVirtualMachineIdItems(null, description, ""));
        assertThrows(FormFillFailure.class, () -> descriptor.doFillSnapshotNameItems(null, description, "", "100"));
    }
}
