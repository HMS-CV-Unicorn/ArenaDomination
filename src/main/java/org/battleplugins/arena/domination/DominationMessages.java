package org.battleplugins.arena.domination;

import org.battleplugins.arena.messages.Message;
import org.battleplugins.arena.messages.Messages;

public final class DominationMessages {
        public static final Message POINT_SET_POSITION = Messages.info("editor-point-set-position",
                        "Type \"point\" to set the capture point location, or \"cancel\" to cancel.");

        public static final Message POINT_SET_RADIUS = Messages.info("editor-point-set-radius",
                        "Enter the capture radius in blocks (e.g. 5). Players within this radius can capture the point.");
        public static final Message INVALID_RADIUS = Messages.error("editor-invalid-radius",
                        "Invalid number. Please enter a positive integer for the radius.");

        public static final Message POINT_SET = Messages.success("dom-point-set", "Capture point set successfully!");
        public static final Message POINT_CAPTURED = Messages.info("dom-point-captured",
                        "The point {} has been <b><green>CAPTURED</green></b> by the <secondary>{}</secondary> team!");
        public static final Message POINT_LOST = Messages.info("dom-point-lost",
                        "The point {} has been <b><red>LOST</red></b> by the <secondary>{}</secondary> team!");

        public static final Message CAPTURE_PROGRESS = Messages.info("dom-capture-progress",
                        "Capture progress: {} <gray>({}%)</gray>");

        static void init() {
                // no-op
        }
}
