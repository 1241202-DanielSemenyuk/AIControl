package eapli.aisafe.app.user.server.server;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class ProtocolResponseBuilderTest {

    @Test
    public void testEmptySuccessResponseReturnsNone() {
        ProtocolResponseBuilder builder = new ProtocolResponseBuilder().success();
        String result = builder.build();
        assertEquals("SUCCESS:NONE", result);
    }

    @Test
    public void testSuccessWithDataAppendsDataDirectly() {
        ProtocolResponseBuilder builder = new ProtocolResponseBuilder().success();
        builder.withData("SOME_RAW_DATA,123,true");
        String result = builder.build();
        assertEquals("SUCCESS:SOME_RAW_DATA,123,true", result);
    }

    @Test
    public void testAddRowFormatsPipesAndSemicolons() {
        ProtocolResponseBuilder builder = new ProtocolResponseBuilder().success();
        builder.addRow("FLIGHT1", "DRAFT", "2026-10-10");
        String result = builder.build();
        assertEquals("SUCCESS:FLIGHT1|DRAFT|2026-10-10;", result);
    }

    @Test
    public void testAddMultipleRowsAppendsCorrectly() {
        ProtocolResponseBuilder builder = new ProtocolResponseBuilder().success();
        builder.addRow("FLIGHT1", "DRAFT");
        builder.addRow("FLIGHT2", "PENDING");
        String result = builder.build();
        assertEquals("SUCCESS:FLIGHT1|DRAFT;FLIGHT2|PENDING;", result);
    }

    @Test
    public void testServerErrorFormatsProperly() {
        ProtocolResponseBuilder builder = new ProtocolResponseBuilder().serverError("TEST_CMD,arg1", "Database connection lost");
        String result = builder.build();
        assertEquals("SERVER_ERROR: TEST_CMD - Database connection lost\n", result);
    }

    @Test
    public void testBadRequestFormatsProperly() {
        ProtocolResponseBuilder builder = new ProtocolResponseBuilder().badRequest("TEST_CMD", "Expected 3 arguments");
        String result = builder.build();
        assertEquals("BAD_REQUEST: TEST_CMD - Expected 3 arguments\n", result);
    }

    @Test
    public void testAddRowWithNullOrEmptyFieldsDoesNotAlterEmptyState() {
        ProtocolResponseBuilder builder = new ProtocolResponseBuilder().success();
        builder.addRow((Object[]) null);
        builder.addRow(new Object[0]);
        String result = builder.build();
        assertEquals("SUCCESS:NONE", result);
    }
}
