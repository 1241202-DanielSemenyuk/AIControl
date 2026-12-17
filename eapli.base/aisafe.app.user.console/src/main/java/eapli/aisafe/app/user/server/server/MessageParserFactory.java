package eapli.aisafe.app.user.server.server;

/**
 * Factory for creating/providing a MessageParser based on the initial message received from a client.
 */
public interface MessageParserFactory {

    /**
     * Determines the appropriate MessageParser strategy based on the initial message.
     * 
     * @param initialMessage The first message sent by the client (usually an AUTH message).
     * @return The specific MessageParser to be used for the connection.
     */
    MessageParser getParser(String initialMessage);
}
