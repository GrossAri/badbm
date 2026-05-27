package edu.touro.mco152.bm.externalsys;

import com.slack.api.Slack;
import com.slack.api.methods.MethodsClient;
import com.slack.api.methods.SlackApiException;
import com.slack.api.methods.request.chat.ChatPostMessageRequest;
import com.slack.api.methods.response.api.ApiTestResponse;
import com.slack.api.methods.response.chat.ChatPostMessageResponse;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * A Slack Manager for BadBM that sends string messages to the pre-designated
 * course Slack channel using a token stored in an external file.
 */
public class SlackManager {
    private static final Logger log = Logger.getLogger("SlackManager");
    private static Slack slack = null;

    /**
     * The channel used for automated course notifications.
     */
    private final String ourChannel = "mco152_auto_notifications";

    private String appName = "App";

    private SlackManager() {
        // disallow private constructor
    }

    /**
     * Constructs a Slack manager for an application.
     *
     * @param appName the application name to include in Slack messages
     */
    public SlackManager(String appName) {
        this.appName = appName;

        if (slack == null) {
            slack = Slack.getInstance();
        }

        try {
            ApiTestResponse testResponse = slack.methods().apiTest(r -> r.foo("bar"));
            if (!testResponse.isOk()) {
                log.severe("Problem with auto-validation of Slack: "
                        + testResponse.getError());
            }
        } catch (IOException | SlackApiException exc) {
            log.log(Level.SEVERE, "SlackManager: Problem with auto-validation of Slack", exc);
        }
    }

    /**
     * Posts a Slack message to the predefined course channel.
     *
     * @param msg the message to post
     * @return true if successful; false otherwise
     */
    public Boolean postMsg2OurChannel(String msg) {
        MethodsClient methods = slack.methods(getSlackToken());

        String postText = String.format("Automated message from <%s>%s: %s",
                System.getProperty("user.name"), appName, msg);

        ChatPostMessageRequest request = ChatPostMessageRequest.builder()
                .channel(ourChannel)
                .text(postText)
                .build();

        ChatPostMessageResponse response;
        try {
            response = methods.chatPostMessage(request);
        } catch (IOException | SlackApiException exc) {
            log.log(Level.SEVERE, "SlackManager: Problem with execution of chatPostMessage", exc);
            return false;
        }

        if (response.isOk()) {
            return true;
        } else {
            log.severe("SlackManager: Problem with Response = " + response);
            return false;
        }
    }

    /**
     * Obtains the Slack security token from an external slacktoken.txt file.
     *
     * @return the Slack token, or a dummy value if the token file is unavailable
     */
    private String getSlackToken() {
        String token = "Unknown Slack Token";
        String tfname = System.getenv("TEMP") + File.separator + "slacktoken.txt";

        try {
            BufferedReader br = new BufferedReader(new FileReader(tfname));
            token = br.readLine();
        } catch (FileNotFoundException e) {
            log.severe("Could not find token file: " + tfname);
        } catch (IOException e) {
            log.log(Level.SEVERE, "Error while reading token", e);
        }

        return token;
    }
}
