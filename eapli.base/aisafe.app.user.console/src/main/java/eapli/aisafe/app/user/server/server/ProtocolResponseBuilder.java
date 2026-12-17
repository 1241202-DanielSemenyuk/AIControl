package eapli.aisafe.app.user.server.server;

/**
 * A cute Builder pattern to standardise TCP Protocol responses.
 */
public class ProtocolResponseBuilder {
    private boolean isError = false;
    private String errorType;
    private String originalRequest;
    private String errorMessage;
    
    private boolean isEmpty = true;
    private final StringBuilder data = new StringBuilder();

    public ProtocolResponseBuilder success() {
        this.isError = false;
        return this;
    }

    public ProtocolResponseBuilder serverError(String originalRequest, String message) {
        this.isError = true;
        this.errorType = "SERVER_ERROR";
        this.originalRequest = originalRequest;
        this.errorMessage = message;
        return this;
    }

    public ProtocolResponseBuilder badRequest(String originalRequest, String message) {
        this.isError = true;
        this.errorType = "BAD_REQUEST";
        this.originalRequest = originalRequest;
        this.errorMessage = message;
        return this;
    }

    /**
     * Adds a row of data separated by '|' and ending with ';'
     */
    public ProtocolResponseBuilder addRow(Object... fields) {
        if (fields == null || fields.length == 0) return this;
        this.isEmpty = false;
        for (int i = 0; i < fields.length; i++) {
            data.append(fields[i]);
            if (i < fields.length - 1) {
                data.append("|");
            }
        }
        data.append(";");
        return this;
    }
    
    /**
     * Adds custom raw data directly without formatting
     */
    public ProtocolResponseBuilder withData(Object rawData) {
        if (rawData != null) {
            this.isEmpty = false;
            this.data.append(rawData);
        }
        return this;
    }

    public String build() {
        if (isError) {
            String command = originalRequest != null ? originalRequest.split(",")[0] : "UNKNOWN_COMMAND";
            return errorType + ": " + command + " - " + errorMessage + "\n";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("SUCCESS:");
        if (isEmpty) {
            sb.append("NONE");
        } else {
            sb.append(data.toString());
        }
        return sb.toString();
    }
}
