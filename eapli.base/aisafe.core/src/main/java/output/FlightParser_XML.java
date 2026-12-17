// Generated from /Users/daniel/Documents/GitHub/sem4pi2526-sem4pi2526_2dj1/eapli.base/aisafe.core/DSL/US083/grammars/FlightParser_XML.g4 by ANTLR 4.13.1
package output;
import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.*;
import org.antlr.v4.runtime.tree.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue"})
public class FlightParser_XML extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.1", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		FLIGHT_DESIGNATOR=1, ROUTE_CODE=2, NUMBER=3, FLIGHT_TYPE=4, DATETIME=5, 
		TIMEZONE=6, AIRPORT_CODE=7, TIMEZONE_OFFSET=8, FLIGHT_MODE=9, UNIT=10, 
		LABEL=11, FLIGHT_DESIGNATOR_KEY=12, TYPE_KEY=13, ROUTE_KEY=14, ROUTE_CODE_KEY=15, 
		LEG_KEY=16, DEPARTURE_KEY=17, ARRIVAL_KEY=18, TIME_KEY=19, FUEL_KEY=20, 
		QUANTITY_KEY=21, UNIT_KEY=22, VALUE_KEY=23, SEGMENTS_KEY=24, MODE_KEY=25, 
		START_KEY=26, END_KEY=27, LATITUDE_KEY=28, LONGITUDE_KEY=29, FLIGHT_PROFILE_KEY=30, 
		CLIMB_KEY=31, DESCEND_KEY=32, CRUISE_KEY=33, ALTITUDE_KEY=34, SPEED_KEY=35, 
		RATE_CLIMB_KEY=36, RATE_DESCENT_KEY=37, DATE_KEY=38, AIRPORT_KEY=39, TIMEZONE_KEY=40, 
		TIMEZONE_OFFSET_KEY=41, WIDTH_KEY=42, QUOTE=43, COLON=44, COMMA=45, SEMI_COLON=46, 
		LEFT_BRACE=47, RIGHT_BRACE=48, LEFT_BRACKET=49, RIGHT_BRACKET=50, XML_DECLARATION=51, 
		OPEN_FLIGHT=52, CLOSE_FLIGHT=53, OPEN_FLIGHT_DESIGNATOR=54, CLOSE_FLIGHT_DESIGNATOR=55, 
		OPEN_TYPE=56, CLOSE_TYPE=57, OPEN_ROUTE=58, CLOSE_ROUTE=59, OPEN_ROUTE_CODE=60, 
		CLOSE_ROUTE_CODE=61, OPEN_DEPARTURE=62, CLOSE_DEPARTURE=63, OPEN_ARRIVAL=64, 
		CLOSE_ARRIVAL=65, OPEN_AIRPORT=66, CLOSE_AIRPORT=67, OPEN_TIME=68, CLOSE_TIME=69, 
		OPEN_DATE=70, CLOSE_DATE=71, OPEN_TIMEZONE=72, CLOSE_TIMEZONE=73, OPEN_TIMEZONE_OFFSET=74, 
		CLOSE_TIMEZONE_OFFSET=75, OPEN_LEGS=76, CLOSE_LEGS=77, OPEN_LEG=78, CLOSE_LEG=79, 
		OPEN_FUEL=80, CLOSE_FUEL=81, OPEN_QUANTITY=82, CLOSE_QUANTITY=83, OPEN_UNIT=84, 
		CLOSE_UNIT=85, OPEN_FLIGHT_PROFILE=86, CLOSE_FLIGHT_PROFILE=87, OPEN_CLIMB=88, 
		CLOSE_CLIMB=89, OPEN_DESCEND=90, CLOSE_DESCEND=91, OPEN_CRUISE=92, CLOSE_CRUISE=93, 
		OPEN_POINT=94, CLOSE_POINT=95, OPEN_ALTITUDE=96, CLOSE_ALTITUDE=97, OPEN_WIDTH=98, 
		CLOSE_WIDTH=99, OPEN_SPEED=100, CLOSE_SPEED=101, OPEN_RATE_CLIMB=102, 
		CLOSE_RATE_CLIMB=103, OPEN_RATE_DESCENT=104, CLOSE_RATE_DESCENT=105, OPEN_VALUE=106, 
		CLOSE_VALUE=107, OPEN_SEGMENTS=108, CLOSE_SEGMENTS=109, OPEN_SEGMENT=110, 
		CLOSE_SEGMENT=111, OPEN_MODE=112, CLOSE_MODE=113, OPEN_START=114, CLOSE_START=115, 
		OPEN_END=116, CLOSE_END=117, OPEN_LATITUDE=118, CLOSE_LATITUDE=119, OPEN_LONGITUDE=120, 
		CLOSE_LONGITUDE=121, WS=122;
	public static final int
		RULE_prog = 0, RULE_flight = 1, RULE_id = 2, RULE_type = 3, RULE_route = 4, 
		RULE_route_code = 5, RULE_departure = 6, RULE_arrival = 7, RULE_airport = 8, 
		RULE_time = 9, RULE_date = 10, RULE_timezone = 11, RULE_timezone_offset = 12, 
		RULE_legs = 13, RULE_leg = 14, RULE_fuel = 15, RULE_quantity = 16, RULE_unit = 17, 
		RULE_flight_profile = 18, RULE_climb = 19, RULE_descend = 20, RULE_cruise = 21, 
		RULE_flight_climb = 22, RULE_flight_descend = 23, RULE_profile_point_climb = 24, 
		RULE_profile_point_descend = 25, RULE_profile_point_common_prefix = 26, 
		RULE_flight_altitude = 27, RULE_width = 28, RULE_flight_speed = 29, RULE_climb_rate = 30, 
		RULE_descend_rate = 31, RULE_value_unit = 32, RULE_segments = 33, RULE_segment = 34, 
		RULE_segment_mode = 35, RULE_start = 36, RULE_end = 37, RULE_latitude = 38, 
		RULE_longitude = 39, RULE_segment_altitude = 40, RULE_quantity_unit = 41;
	private static String[] makeRuleNames() {
		return new String[] {
			"prog", "flight", "id", "type", "route", "route_code", "departure", "arrival", 
			"airport", "time", "date", "timezone", "timezone_offset", "legs", "leg", 
			"fuel", "quantity", "unit", "flight_profile", "climb", "descend", "cruise", 
			"flight_climb", "flight_descend", "profile_point_climb", "profile_point_descend", 
			"profile_point_common_prefix", "flight_altitude", "width", "flight_speed", 
			"climb_rate", "descend_rate", "value_unit", "segments", "segment", "segment_mode", 
			"start", "end", "latitude", "longitude", "segment_altitude", "quantity_unit"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, null, null, null, null, null, "'UTC'", null, null, null, null, 
			null, null, "'\"Type\"'", "'\"Route\"'", "'\"RouteCode\"'", "'\"Leg\"'", 
			"'\"Departure\"'", "'\"Arrival\"'", "'\"Time\"'", "'\"Fuel\"'", "'\"Quantity\"'", 
			"'\"Unit\"'", "'\"Value\"'", "'\"Segments\"'", "'\"Mode\"'", "'\"Start\"'", 
			"'\"End\"'", "'\"Latitude\"'", "'\"Longitude\"'", null, "'\"Climb\"'", 
			"'\"Descend\"'", "'\"Cruise\"'", "'\"Altitude\"'", "'\"Speed\"'", "'\"RateClimb\"'", 
			"'\"RateDescent\"'", "'\"Date\"'", "'\"Airport\"'", "'\"TimeZone\"'", 
			"'\"TimezoneOffset\"'", "'\"Width\"'", "'\"'", "':'", "','", "';'", "'{'", 
			"'}'", "'['", "']'", null, "'<Flight>'", "'</Flight>'", null, null, "'<Type>'", 
			"'</Type>'", "'<Route>'", "'</Route>'", "'<RouteCode>'", "'</RouteCode>'", 
			"'<Departure>'", "'</Departure>'", "'<Arrival>'", "'</Arrival>'", "'<Airport>'", 
			"'</Airport>'", "'<Time>'", "'</Time>'", "'<Date>'", "'</Date>'", "'<TimeZone>'", 
			"'</TimeZone>'", "'<TimezoneOffset>'", "'</TimezoneOffset>'", "'<Legs>'", 
			"'</Legs>'", "'<Leg>'", "'</Leg>'", "'<Fuel>'", "'</Fuel>'", "'<Quantity>'", 
			"'</Quantity>'", "'<Unit>'", "'</Unit>'", "'<FlightProfile>'", "'</FlightProfile>'", 
			"'<Climb>'", "'</Climb>'", "'<Descend>'", "'</Descend>'", "'<Cruise>'", 
			"'</Cruise>'", "'<Point>'", "'</Point>'", "'<Altitude>'", "'</Altitude>'", 
			"'<Width>'", "'</Width>'", "'<Speed>'", "'</Speed>'", "'<RateClimb>'", 
			"'</RateClimb>'", "'<RateDescent>'", "'</RateDescent>'", "'<Value>'", 
			"'</Value>'", "'<Segments>'", "'</Segments>'", "'<Segment>'", "'</Segment>'", 
			"'<Mode>'", "'</Mode>'", "'<Start>'", "'</Start>'", "'<End>'", "'</End>'", 
			"'<Latitude>'", "'</Latitude>'", "'<Longitude>'", "'</Longitude>'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, "FLIGHT_DESIGNATOR", "ROUTE_CODE", "NUMBER", "FLIGHT_TYPE", "DATETIME", 
			"TIMEZONE", "AIRPORT_CODE", "TIMEZONE_OFFSET", "FLIGHT_MODE", "UNIT", 
			"LABEL", "FLIGHT_DESIGNATOR_KEY", "TYPE_KEY", "ROUTE_KEY", "ROUTE_CODE_KEY", 
			"LEG_KEY", "DEPARTURE_KEY", "ARRIVAL_KEY", "TIME_KEY", "FUEL_KEY", "QUANTITY_KEY", 
			"UNIT_KEY", "VALUE_KEY", "SEGMENTS_KEY", "MODE_KEY", "START_KEY", "END_KEY", 
			"LATITUDE_KEY", "LONGITUDE_KEY", "FLIGHT_PROFILE_KEY", "CLIMB_KEY", "DESCEND_KEY", 
			"CRUISE_KEY", "ALTITUDE_KEY", "SPEED_KEY", "RATE_CLIMB_KEY", "RATE_DESCENT_KEY", 
			"DATE_KEY", "AIRPORT_KEY", "TIMEZONE_KEY", "TIMEZONE_OFFSET_KEY", "WIDTH_KEY", 
			"QUOTE", "COLON", "COMMA", "SEMI_COLON", "LEFT_BRACE", "RIGHT_BRACE", 
			"LEFT_BRACKET", "RIGHT_BRACKET", "XML_DECLARATION", "OPEN_FLIGHT", "CLOSE_FLIGHT", 
			"OPEN_FLIGHT_DESIGNATOR", "CLOSE_FLIGHT_DESIGNATOR", "OPEN_TYPE", "CLOSE_TYPE", 
			"OPEN_ROUTE", "CLOSE_ROUTE", "OPEN_ROUTE_CODE", "CLOSE_ROUTE_CODE", "OPEN_DEPARTURE", 
			"CLOSE_DEPARTURE", "OPEN_ARRIVAL", "CLOSE_ARRIVAL", "OPEN_AIRPORT", "CLOSE_AIRPORT", 
			"OPEN_TIME", "CLOSE_TIME", "OPEN_DATE", "CLOSE_DATE", "OPEN_TIMEZONE", 
			"CLOSE_TIMEZONE", "OPEN_TIMEZONE_OFFSET", "CLOSE_TIMEZONE_OFFSET", "OPEN_LEGS", 
			"CLOSE_LEGS", "OPEN_LEG", "CLOSE_LEG", "OPEN_FUEL", "CLOSE_FUEL", "OPEN_QUANTITY", 
			"CLOSE_QUANTITY", "OPEN_UNIT", "CLOSE_UNIT", "OPEN_FLIGHT_PROFILE", "CLOSE_FLIGHT_PROFILE", 
			"OPEN_CLIMB", "CLOSE_CLIMB", "OPEN_DESCEND", "CLOSE_DESCEND", "OPEN_CRUISE", 
			"CLOSE_CRUISE", "OPEN_POINT", "CLOSE_POINT", "OPEN_ALTITUDE", "CLOSE_ALTITUDE", 
			"OPEN_WIDTH", "CLOSE_WIDTH", "OPEN_SPEED", "CLOSE_SPEED", "OPEN_RATE_CLIMB", 
			"CLOSE_RATE_CLIMB", "OPEN_RATE_DESCENT", "CLOSE_RATE_DESCENT", "OPEN_VALUE", 
			"CLOSE_VALUE", "OPEN_SEGMENTS", "CLOSE_SEGMENTS", "OPEN_SEGMENT", "CLOSE_SEGMENT", 
			"OPEN_MODE", "CLOSE_MODE", "OPEN_START", "CLOSE_START", "OPEN_END", "CLOSE_END", 
			"OPEN_LATITUDE", "CLOSE_LATITUDE", "OPEN_LONGITUDE", "CLOSE_LONGITUDE", 
			"WS"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}

	@Override
	public String getGrammarFileName() { return "FlightParser_XML.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }

	public FlightParser_XML(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ProgContext extends ParserRuleContext {
		public FlightContext flight() {
			return getRuleContext(FlightContext.class,0);
		}
		public TerminalNode EOF() { return getToken(FlightParser_XML.EOF, 0); }
		public ProgContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_prog; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterProg(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitProg(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitProg(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ProgContext prog() throws RecognitionException {
		ProgContext _localctx = new ProgContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_prog);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(84);
			flight();
			setState(85);
			match(EOF);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class FlightContext extends ParserRuleContext {
		public TerminalNode OPEN_FLIGHT() { return getToken(FlightParser_XML.OPEN_FLIGHT, 0); }
		public IdContext id() {
			return getRuleContext(IdContext.class,0);
		}
		public TypeContext type() {
			return getRuleContext(TypeContext.class,0);
		}
		public RouteContext route() {
			return getRuleContext(RouteContext.class,0);
		}
		public LegsContext legs() {
			return getRuleContext(LegsContext.class,0);
		}
		public TerminalNode CLOSE_FLIGHT() { return getToken(FlightParser_XML.CLOSE_FLIGHT, 0); }
		public FlightContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_flight; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterFlight(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitFlight(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitFlight(this);
			else return visitor.visitChildren(this);
		}
	}

	public final FlightContext flight() throws RecognitionException {
		FlightContext _localctx = new FlightContext(_ctx, getState());
		enterRule(_localctx, 2, RULE_flight);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(87);
			match(OPEN_FLIGHT);
			setState(88);
			id();
			setState(89);
			type();
			setState(90);
			route();
			setState(91);
			legs();
			setState(92);
			match(CLOSE_FLIGHT);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class IdContext extends ParserRuleContext {
		public TerminalNode OPEN_FLIGHT_DESIGNATOR() { return getToken(FlightParser_XML.OPEN_FLIGHT_DESIGNATOR, 0); }
		public TerminalNode FLIGHT_DESIGNATOR() { return getToken(FlightParser_XML.FLIGHT_DESIGNATOR, 0); }
		public TerminalNode CLOSE_FLIGHT_DESIGNATOR() { return getToken(FlightParser_XML.CLOSE_FLIGHT_DESIGNATOR, 0); }
		public IdContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_id; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterId(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitId(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitId(this);
			else return visitor.visitChildren(this);
		}
	}

	public final IdContext id() throws RecognitionException {
		IdContext _localctx = new IdContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_id);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(94);
			match(OPEN_FLIGHT_DESIGNATOR);
			setState(95);
			match(FLIGHT_DESIGNATOR);
			setState(96);
			match(CLOSE_FLIGHT_DESIGNATOR);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TypeContext extends ParserRuleContext {
		public TerminalNode OPEN_TYPE() { return getToken(FlightParser_XML.OPEN_TYPE, 0); }
		public TerminalNode FLIGHT_TYPE() { return getToken(FlightParser_XML.FLIGHT_TYPE, 0); }
		public TerminalNode CLOSE_TYPE() { return getToken(FlightParser_XML.CLOSE_TYPE, 0); }
		public TypeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_type; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterType(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitType(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitType(this);
			else return visitor.visitChildren(this);
		}
	}

	public final TypeContext type() throws RecognitionException {
		TypeContext _localctx = new TypeContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_type);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(98);
			match(OPEN_TYPE);
			setState(99);
			match(FLIGHT_TYPE);
			setState(100);
			match(CLOSE_TYPE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class RouteContext extends ParserRuleContext {
		public TerminalNode OPEN_ROUTE() { return getToken(FlightParser_XML.OPEN_ROUTE, 0); }
		public Route_codeContext route_code() {
			return getRuleContext(Route_codeContext.class,0);
		}
		public DepartureContext departure() {
			return getRuleContext(DepartureContext.class,0);
		}
		public ArrivalContext arrival() {
			return getRuleContext(ArrivalContext.class,0);
		}
		public TerminalNode CLOSE_ROUTE() { return getToken(FlightParser_XML.CLOSE_ROUTE, 0); }
		public RouteContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_route; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterRoute(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitRoute(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitRoute(this);
			else return visitor.visitChildren(this);
		}
	}

	public final RouteContext route() throws RecognitionException {
		RouteContext _localctx = new RouteContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_route);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(102);
			match(OPEN_ROUTE);
			setState(103);
			route_code();
			setState(104);
			departure();
			setState(105);
			arrival();
			setState(106);
			match(CLOSE_ROUTE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Route_codeContext extends ParserRuleContext {
		public TerminalNode OPEN_ROUTE_CODE() { return getToken(FlightParser_XML.OPEN_ROUTE_CODE, 0); }
		public TerminalNode CLOSE_ROUTE_CODE() { return getToken(FlightParser_XML.CLOSE_ROUTE_CODE, 0); }
		public TerminalNode ROUTE_CODE() { return getToken(FlightParser_XML.ROUTE_CODE, 0); }
		public TerminalNode FLIGHT_DESIGNATOR() { return getToken(FlightParser_XML.FLIGHT_DESIGNATOR, 0); }
		public Route_codeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_route_code; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterRoute_code(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitRoute_code(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitRoute_code(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Route_codeContext route_code() throws RecognitionException {
		Route_codeContext _localctx = new Route_codeContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_route_code);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(108);
			match(OPEN_ROUTE_CODE);
			setState(109);
			_la = _input.LA(1);
			if ( !(_la==FLIGHT_DESIGNATOR || _la==ROUTE_CODE) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			setState(110);
			match(CLOSE_ROUTE_CODE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DepartureContext extends ParserRuleContext {
		public TerminalNode OPEN_DEPARTURE() { return getToken(FlightParser_XML.OPEN_DEPARTURE, 0); }
		public AirportContext airport() {
			return getRuleContext(AirportContext.class,0);
		}
		public TimeContext time() {
			return getRuleContext(TimeContext.class,0);
		}
		public TerminalNode CLOSE_DEPARTURE() { return getToken(FlightParser_XML.CLOSE_DEPARTURE, 0); }
		public DepartureContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_departure; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterDeparture(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitDeparture(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitDeparture(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DepartureContext departure() throws RecognitionException {
		DepartureContext _localctx = new DepartureContext(_ctx, getState());
		enterRule(_localctx, 12, RULE_departure);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(112);
			match(OPEN_DEPARTURE);
			setState(113);
			airport();
			setState(114);
			time();
			setState(115);
			match(CLOSE_DEPARTURE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ArrivalContext extends ParserRuleContext {
		public TerminalNode OPEN_ARRIVAL() { return getToken(FlightParser_XML.OPEN_ARRIVAL, 0); }
		public AirportContext airport() {
			return getRuleContext(AirportContext.class,0);
		}
		public TimeContext time() {
			return getRuleContext(TimeContext.class,0);
		}
		public TerminalNode CLOSE_ARRIVAL() { return getToken(FlightParser_XML.CLOSE_ARRIVAL, 0); }
		public ArrivalContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_arrival; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterArrival(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitArrival(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitArrival(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ArrivalContext arrival() throws RecognitionException {
		ArrivalContext _localctx = new ArrivalContext(_ctx, getState());
		enterRule(_localctx, 14, RULE_arrival);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(117);
			match(OPEN_ARRIVAL);
			setState(118);
			airport();
			setState(119);
			time();
			setState(120);
			match(CLOSE_ARRIVAL);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class AirportContext extends ParserRuleContext {
		public TerminalNode OPEN_AIRPORT() { return getToken(FlightParser_XML.OPEN_AIRPORT, 0); }
		public TerminalNode AIRPORT_CODE() { return getToken(FlightParser_XML.AIRPORT_CODE, 0); }
		public TerminalNode CLOSE_AIRPORT() { return getToken(FlightParser_XML.CLOSE_AIRPORT, 0); }
		public AirportContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_airport; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterAirport(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitAirport(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitAirport(this);
			else return visitor.visitChildren(this);
		}
	}

	public final AirportContext airport() throws RecognitionException {
		AirportContext _localctx = new AirportContext(_ctx, getState());
		enterRule(_localctx, 16, RULE_airport);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(122);
			match(OPEN_AIRPORT);
			setState(123);
			match(AIRPORT_CODE);
			setState(124);
			match(CLOSE_AIRPORT);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TimeContext extends ParserRuleContext {
		public TerminalNode OPEN_TIME() { return getToken(FlightParser_XML.OPEN_TIME, 0); }
		public DateContext date() {
			return getRuleContext(DateContext.class,0);
		}
		public TimezoneContext timezone() {
			return getRuleContext(TimezoneContext.class,0);
		}
		public Timezone_offsetContext timezone_offset() {
			return getRuleContext(Timezone_offsetContext.class,0);
		}
		public TerminalNode CLOSE_TIME() { return getToken(FlightParser_XML.CLOSE_TIME, 0); }
		public TimeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_time; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterTime(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitTime(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitTime(this);
			else return visitor.visitChildren(this);
		}
	}

	public final TimeContext time() throws RecognitionException {
		TimeContext _localctx = new TimeContext(_ctx, getState());
		enterRule(_localctx, 18, RULE_time);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(126);
			match(OPEN_TIME);
			setState(127);
			date();
			setState(128);
			timezone();
			setState(129);
			timezone_offset();
			setState(130);
			match(CLOSE_TIME);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DateContext extends ParserRuleContext {
		public TerminalNode OPEN_DATE() { return getToken(FlightParser_XML.OPEN_DATE, 0); }
		public TerminalNode DATETIME() { return getToken(FlightParser_XML.DATETIME, 0); }
		public TerminalNode CLOSE_DATE() { return getToken(FlightParser_XML.CLOSE_DATE, 0); }
		public DateContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_date; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterDate(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitDate(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitDate(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DateContext date() throws RecognitionException {
		DateContext _localctx = new DateContext(_ctx, getState());
		enterRule(_localctx, 20, RULE_date);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(132);
			match(OPEN_DATE);
			setState(133);
			match(DATETIME);
			setState(134);
			match(CLOSE_DATE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TimezoneContext extends ParserRuleContext {
		public TerminalNode OPEN_TIMEZONE() { return getToken(FlightParser_XML.OPEN_TIMEZONE, 0); }
		public TerminalNode TIMEZONE() { return getToken(FlightParser_XML.TIMEZONE, 0); }
		public TerminalNode CLOSE_TIMEZONE() { return getToken(FlightParser_XML.CLOSE_TIMEZONE, 0); }
		public TimezoneContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_timezone; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterTimezone(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitTimezone(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitTimezone(this);
			else return visitor.visitChildren(this);
		}
	}

	public final TimezoneContext timezone() throws RecognitionException {
		TimezoneContext _localctx = new TimezoneContext(_ctx, getState());
		enterRule(_localctx, 22, RULE_timezone);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(136);
			match(OPEN_TIMEZONE);
			setState(137);
			match(TIMEZONE);
			setState(138);
			match(CLOSE_TIMEZONE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Timezone_offsetContext extends ParserRuleContext {
		public TerminalNode OPEN_TIMEZONE_OFFSET() { return getToken(FlightParser_XML.OPEN_TIMEZONE_OFFSET, 0); }
		public TerminalNode TIMEZONE_OFFSET() { return getToken(FlightParser_XML.TIMEZONE_OFFSET, 0); }
		public TerminalNode CLOSE_TIMEZONE_OFFSET() { return getToken(FlightParser_XML.CLOSE_TIMEZONE_OFFSET, 0); }
		public Timezone_offsetContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_timezone_offset; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterTimezone_offset(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitTimezone_offset(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitTimezone_offset(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Timezone_offsetContext timezone_offset() throws RecognitionException {
		Timezone_offsetContext _localctx = new Timezone_offsetContext(_ctx, getState());
		enterRule(_localctx, 24, RULE_timezone_offset);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(140);
			match(OPEN_TIMEZONE_OFFSET);
			setState(141);
			match(TIMEZONE_OFFSET);
			setState(142);
			match(CLOSE_TIMEZONE_OFFSET);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class LegsContext extends ParserRuleContext {
		public TerminalNode OPEN_LEGS() { return getToken(FlightParser_XML.OPEN_LEGS, 0); }
		public TerminalNode CLOSE_LEGS() { return getToken(FlightParser_XML.CLOSE_LEGS, 0); }
		public List<LegContext> leg() {
			return getRuleContexts(LegContext.class);
		}
		public LegContext leg(int i) {
			return getRuleContext(LegContext.class,i);
		}
		public LegsContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_legs; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterLegs(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitLegs(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitLegs(this);
			else return visitor.visitChildren(this);
		}
	}

	public final LegsContext legs() throws RecognitionException {
		LegsContext _localctx = new LegsContext(_ctx, getState());
		enterRule(_localctx, 26, RULE_legs);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(144);
			match(OPEN_LEGS);
			setState(146); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(145);
				leg();
				}
				}
				setState(148); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==OPEN_LEG );
			setState(150);
			match(CLOSE_LEGS);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class LegContext extends ParserRuleContext {
		public TerminalNode OPEN_LEG() { return getToken(FlightParser_XML.OPEN_LEG, 0); }
		public DepartureContext departure() {
			return getRuleContext(DepartureContext.class,0);
		}
		public ArrivalContext arrival() {
			return getRuleContext(ArrivalContext.class,0);
		}
		public FuelContext fuel() {
			return getRuleContext(FuelContext.class,0);
		}
		public SegmentsContext segments() {
			return getRuleContext(SegmentsContext.class,0);
		}
		public TerminalNode CLOSE_LEG() { return getToken(FlightParser_XML.CLOSE_LEG, 0); }
		public Flight_profileContext flight_profile() {
			return getRuleContext(Flight_profileContext.class,0);
		}
		public LegContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_leg; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterLeg(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitLeg(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitLeg(this);
			else return visitor.visitChildren(this);
		}
	}

	public final LegContext leg() throws RecognitionException {
		LegContext _localctx = new LegContext(_ctx, getState());
		enterRule(_localctx, 28, RULE_leg);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(152);
			match(OPEN_LEG);
			setState(153);
			departure();
			setState(154);
			arrival();
			setState(155);
			fuel();
			setState(157);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==OPEN_FLIGHT_PROFILE) {
				{
				setState(156);
				flight_profile();
				}
			}

			setState(159);
			segments();
			setState(160);
			match(CLOSE_LEG);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class FuelContext extends ParserRuleContext {
		public TerminalNode OPEN_FUEL() { return getToken(FlightParser_XML.OPEN_FUEL, 0); }
		public QuantityContext quantity() {
			return getRuleContext(QuantityContext.class,0);
		}
		public UnitContext unit() {
			return getRuleContext(UnitContext.class,0);
		}
		public TerminalNode CLOSE_FUEL() { return getToken(FlightParser_XML.CLOSE_FUEL, 0); }
		public FuelContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_fuel; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterFuel(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitFuel(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitFuel(this);
			else return visitor.visitChildren(this);
		}
	}

	public final FuelContext fuel() throws RecognitionException {
		FuelContext _localctx = new FuelContext(_ctx, getState());
		enterRule(_localctx, 30, RULE_fuel);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(162);
			match(OPEN_FUEL);
			setState(163);
			quantity();
			setState(164);
			unit();
			setState(165);
			match(CLOSE_FUEL);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class QuantityContext extends ParserRuleContext {
		public TerminalNode OPEN_QUANTITY() { return getToken(FlightParser_XML.OPEN_QUANTITY, 0); }
		public TerminalNode NUMBER() { return getToken(FlightParser_XML.NUMBER, 0); }
		public TerminalNode CLOSE_QUANTITY() { return getToken(FlightParser_XML.CLOSE_QUANTITY, 0); }
		public QuantityContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_quantity; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterQuantity(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitQuantity(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitQuantity(this);
			else return visitor.visitChildren(this);
		}
	}

	public final QuantityContext quantity() throws RecognitionException {
		QuantityContext _localctx = new QuantityContext(_ctx, getState());
		enterRule(_localctx, 32, RULE_quantity);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(167);
			match(OPEN_QUANTITY);
			setState(168);
			match(NUMBER);
			setState(169);
			match(CLOSE_QUANTITY);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class UnitContext extends ParserRuleContext {
		public TerminalNode OPEN_UNIT() { return getToken(FlightParser_XML.OPEN_UNIT, 0); }
		public TerminalNode UNIT() { return getToken(FlightParser_XML.UNIT, 0); }
		public TerminalNode CLOSE_UNIT() { return getToken(FlightParser_XML.CLOSE_UNIT, 0); }
		public UnitContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_unit; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterUnit(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitUnit(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitUnit(this);
			else return visitor.visitChildren(this);
		}
	}

	public final UnitContext unit() throws RecognitionException {
		UnitContext _localctx = new UnitContext(_ctx, getState());
		enterRule(_localctx, 34, RULE_unit);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(171);
			match(OPEN_UNIT);
			setState(172);
			match(UNIT);
			setState(173);
			match(CLOSE_UNIT);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Flight_profileContext extends ParserRuleContext {
		public TerminalNode OPEN_FLIGHT_PROFILE() { return getToken(FlightParser_XML.OPEN_FLIGHT_PROFILE, 0); }
		public ClimbContext climb() {
			return getRuleContext(ClimbContext.class,0);
		}
		public DescendContext descend() {
			return getRuleContext(DescendContext.class,0);
		}
		public CruiseContext cruise() {
			return getRuleContext(CruiseContext.class,0);
		}
		public TerminalNode CLOSE_FLIGHT_PROFILE() { return getToken(FlightParser_XML.CLOSE_FLIGHT_PROFILE, 0); }
		public Flight_profileContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_flight_profile; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterFlight_profile(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitFlight_profile(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitFlight_profile(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Flight_profileContext flight_profile() throws RecognitionException {
		Flight_profileContext _localctx = new Flight_profileContext(_ctx, getState());
		enterRule(_localctx, 36, RULE_flight_profile);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(175);
			match(OPEN_FLIGHT_PROFILE);
			setState(176);
			climb();
			setState(177);
			descend();
			setState(178);
			cruise();
			setState(179);
			match(CLOSE_FLIGHT_PROFILE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ClimbContext extends ParserRuleContext {
		public TerminalNode OPEN_CLIMB() { return getToken(FlightParser_XML.OPEN_CLIMB, 0); }
		public TerminalNode CLOSE_CLIMB() { return getToken(FlightParser_XML.CLOSE_CLIMB, 0); }
		public List<Flight_climbContext> flight_climb() {
			return getRuleContexts(Flight_climbContext.class);
		}
		public Flight_climbContext flight_climb(int i) {
			return getRuleContext(Flight_climbContext.class,i);
		}
		public ClimbContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_climb; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterClimb(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitClimb(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitClimb(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ClimbContext climb() throws RecognitionException {
		ClimbContext _localctx = new ClimbContext(_ctx, getState());
		enterRule(_localctx, 38, RULE_climb);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(181);
			match(OPEN_CLIMB);
			setState(183); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(182);
				flight_climb();
				}
				}
				setState(185); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==OPEN_POINT );
			setState(187);
			match(CLOSE_CLIMB);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DescendContext extends ParserRuleContext {
		public TerminalNode OPEN_DESCEND() { return getToken(FlightParser_XML.OPEN_DESCEND, 0); }
		public TerminalNode CLOSE_DESCEND() { return getToken(FlightParser_XML.CLOSE_DESCEND, 0); }
		public List<Flight_descendContext> flight_descend() {
			return getRuleContexts(Flight_descendContext.class);
		}
		public Flight_descendContext flight_descend(int i) {
			return getRuleContext(Flight_descendContext.class,i);
		}
		public DescendContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_descend; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterDescend(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitDescend(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitDescend(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DescendContext descend() throws RecognitionException {
		DescendContext _localctx = new DescendContext(_ctx, getState());
		enterRule(_localctx, 40, RULE_descend);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(189);
			match(OPEN_DESCEND);
			setState(191); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(190);
				flight_descend();
				}
				}
				setState(193); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==OPEN_POINT );
			setState(195);
			match(CLOSE_DESCEND);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class CruiseContext extends ParserRuleContext {
		public TerminalNode OPEN_CRUISE() { return getToken(FlightParser_XML.OPEN_CRUISE, 0); }
		public Flight_speedContext flight_speed() {
			return getRuleContext(Flight_speedContext.class,0);
		}
		public TerminalNode CLOSE_CRUISE() { return getToken(FlightParser_XML.CLOSE_CRUISE, 0); }
		public CruiseContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_cruise; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterCruise(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitCruise(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitCruise(this);
			else return visitor.visitChildren(this);
		}
	}

	public final CruiseContext cruise() throws RecognitionException {
		CruiseContext _localctx = new CruiseContext(_ctx, getState());
		enterRule(_localctx, 42, RULE_cruise);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(197);
			match(OPEN_CRUISE);
			setState(198);
			flight_speed();
			setState(199);
			match(CLOSE_CRUISE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Flight_climbContext extends ParserRuleContext {
		public Profile_point_climbContext profile_point_climb() {
			return getRuleContext(Profile_point_climbContext.class,0);
		}
		public Flight_climbContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_flight_climb; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterFlight_climb(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitFlight_climb(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitFlight_climb(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Flight_climbContext flight_climb() throws RecognitionException {
		Flight_climbContext _localctx = new Flight_climbContext(_ctx, getState());
		enterRule(_localctx, 44, RULE_flight_climb);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(201);
			profile_point_climb();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Flight_descendContext extends ParserRuleContext {
		public Profile_point_descendContext profile_point_descend() {
			return getRuleContext(Profile_point_descendContext.class,0);
		}
		public Flight_descendContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_flight_descend; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterFlight_descend(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitFlight_descend(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitFlight_descend(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Flight_descendContext flight_descend() throws RecognitionException {
		Flight_descendContext _localctx = new Flight_descendContext(_ctx, getState());
		enterRule(_localctx, 46, RULE_flight_descend);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(203);
			profile_point_descend();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Profile_point_climbContext extends ParserRuleContext {
		public TerminalNode OPEN_POINT() { return getToken(FlightParser_XML.OPEN_POINT, 0); }
		public Profile_point_common_prefixContext profile_point_common_prefix() {
			return getRuleContext(Profile_point_common_prefixContext.class,0);
		}
		public Climb_rateContext climb_rate() {
			return getRuleContext(Climb_rateContext.class,0);
		}
		public TerminalNode CLOSE_POINT() { return getToken(FlightParser_XML.CLOSE_POINT, 0); }
		public Profile_point_climbContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_profile_point_climb; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterProfile_point_climb(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitProfile_point_climb(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitProfile_point_climb(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Profile_point_climbContext profile_point_climb() throws RecognitionException {
		Profile_point_climbContext _localctx = new Profile_point_climbContext(_ctx, getState());
		enterRule(_localctx, 48, RULE_profile_point_climb);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(205);
			match(OPEN_POINT);
			setState(206);
			profile_point_common_prefix();
			setState(207);
			climb_rate();
			setState(208);
			match(CLOSE_POINT);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Profile_point_descendContext extends ParserRuleContext {
		public TerminalNode OPEN_POINT() { return getToken(FlightParser_XML.OPEN_POINT, 0); }
		public Profile_point_common_prefixContext profile_point_common_prefix() {
			return getRuleContext(Profile_point_common_prefixContext.class,0);
		}
		public Descend_rateContext descend_rate() {
			return getRuleContext(Descend_rateContext.class,0);
		}
		public TerminalNode CLOSE_POINT() { return getToken(FlightParser_XML.CLOSE_POINT, 0); }
		public Profile_point_descendContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_profile_point_descend; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterProfile_point_descend(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitProfile_point_descend(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitProfile_point_descend(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Profile_point_descendContext profile_point_descend() throws RecognitionException {
		Profile_point_descendContext _localctx = new Profile_point_descendContext(_ctx, getState());
		enterRule(_localctx, 50, RULE_profile_point_descend);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(210);
			match(OPEN_POINT);
			setState(211);
			profile_point_common_prefix();
			setState(212);
			descend_rate();
			setState(213);
			match(CLOSE_POINT);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Profile_point_common_prefixContext extends ParserRuleContext {
		public Flight_altitudeContext flight_altitude() {
			return getRuleContext(Flight_altitudeContext.class,0);
		}
		public WidthContext width() {
			return getRuleContext(WidthContext.class,0);
		}
		public Flight_speedContext flight_speed() {
			return getRuleContext(Flight_speedContext.class,0);
		}
		public Profile_point_common_prefixContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_profile_point_common_prefix; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterProfile_point_common_prefix(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitProfile_point_common_prefix(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitProfile_point_common_prefix(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Profile_point_common_prefixContext profile_point_common_prefix() throws RecognitionException {
		Profile_point_common_prefixContext _localctx = new Profile_point_common_prefixContext(_ctx, getState());
		enterRule(_localctx, 52, RULE_profile_point_common_prefix);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(215);
			flight_altitude();
			setState(216);
			width();
			setState(217);
			flight_speed();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Flight_altitudeContext extends ParserRuleContext {
		public TerminalNode OPEN_ALTITUDE() { return getToken(FlightParser_XML.OPEN_ALTITUDE, 0); }
		public Value_unitContext value_unit() {
			return getRuleContext(Value_unitContext.class,0);
		}
		public TerminalNode CLOSE_ALTITUDE() { return getToken(FlightParser_XML.CLOSE_ALTITUDE, 0); }
		public Flight_altitudeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_flight_altitude; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterFlight_altitude(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitFlight_altitude(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitFlight_altitude(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Flight_altitudeContext flight_altitude() throws RecognitionException {
		Flight_altitudeContext _localctx = new Flight_altitudeContext(_ctx, getState());
		enterRule(_localctx, 54, RULE_flight_altitude);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(219);
			match(OPEN_ALTITUDE);
			setState(220);
			value_unit();
			setState(221);
			match(CLOSE_ALTITUDE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class WidthContext extends ParserRuleContext {
		public TerminalNode OPEN_WIDTH() { return getToken(FlightParser_XML.OPEN_WIDTH, 0); }
		public TerminalNode NUMBER() { return getToken(FlightParser_XML.NUMBER, 0); }
		public TerminalNode CLOSE_WIDTH() { return getToken(FlightParser_XML.CLOSE_WIDTH, 0); }
		public WidthContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_width; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterWidth(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitWidth(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitWidth(this);
			else return visitor.visitChildren(this);
		}
	}

	public final WidthContext width() throws RecognitionException {
		WidthContext _localctx = new WidthContext(_ctx, getState());
		enterRule(_localctx, 56, RULE_width);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(223);
			match(OPEN_WIDTH);
			setState(224);
			match(NUMBER);
			setState(225);
			match(CLOSE_WIDTH);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Flight_speedContext extends ParserRuleContext {
		public TerminalNode OPEN_SPEED() { return getToken(FlightParser_XML.OPEN_SPEED, 0); }
		public Value_unitContext value_unit() {
			return getRuleContext(Value_unitContext.class,0);
		}
		public TerminalNode CLOSE_SPEED() { return getToken(FlightParser_XML.CLOSE_SPEED, 0); }
		public Flight_speedContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_flight_speed; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterFlight_speed(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitFlight_speed(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitFlight_speed(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Flight_speedContext flight_speed() throws RecognitionException {
		Flight_speedContext _localctx = new Flight_speedContext(_ctx, getState());
		enterRule(_localctx, 58, RULE_flight_speed);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(227);
			match(OPEN_SPEED);
			setState(228);
			value_unit();
			setState(229);
			match(CLOSE_SPEED);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Climb_rateContext extends ParserRuleContext {
		public TerminalNode OPEN_RATE_CLIMB() { return getToken(FlightParser_XML.OPEN_RATE_CLIMB, 0); }
		public Value_unitContext value_unit() {
			return getRuleContext(Value_unitContext.class,0);
		}
		public TerminalNode CLOSE_RATE_CLIMB() { return getToken(FlightParser_XML.CLOSE_RATE_CLIMB, 0); }
		public Climb_rateContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_climb_rate; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterClimb_rate(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitClimb_rate(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitClimb_rate(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Climb_rateContext climb_rate() throws RecognitionException {
		Climb_rateContext _localctx = new Climb_rateContext(_ctx, getState());
		enterRule(_localctx, 60, RULE_climb_rate);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(231);
			match(OPEN_RATE_CLIMB);
			setState(232);
			value_unit();
			setState(233);
			match(CLOSE_RATE_CLIMB);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Descend_rateContext extends ParserRuleContext {
		public TerminalNode OPEN_RATE_DESCENT() { return getToken(FlightParser_XML.OPEN_RATE_DESCENT, 0); }
		public Value_unitContext value_unit() {
			return getRuleContext(Value_unitContext.class,0);
		}
		public TerminalNode CLOSE_RATE_DESCENT() { return getToken(FlightParser_XML.CLOSE_RATE_DESCENT, 0); }
		public Descend_rateContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_descend_rate; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterDescend_rate(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitDescend_rate(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitDescend_rate(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Descend_rateContext descend_rate() throws RecognitionException {
		Descend_rateContext _localctx = new Descend_rateContext(_ctx, getState());
		enterRule(_localctx, 62, RULE_descend_rate);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(235);
			match(OPEN_RATE_DESCENT);
			setState(236);
			value_unit();
			setState(237);
			match(CLOSE_RATE_DESCENT);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Value_unitContext extends ParserRuleContext {
		public TerminalNode OPEN_VALUE() { return getToken(FlightParser_XML.OPEN_VALUE, 0); }
		public TerminalNode NUMBER() { return getToken(FlightParser_XML.NUMBER, 0); }
		public TerminalNode CLOSE_VALUE() { return getToken(FlightParser_XML.CLOSE_VALUE, 0); }
		public TerminalNode OPEN_UNIT() { return getToken(FlightParser_XML.OPEN_UNIT, 0); }
		public TerminalNode UNIT() { return getToken(FlightParser_XML.UNIT, 0); }
		public TerminalNode CLOSE_UNIT() { return getToken(FlightParser_XML.CLOSE_UNIT, 0); }
		public Value_unitContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_value_unit; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterValue_unit(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitValue_unit(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitValue_unit(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Value_unitContext value_unit() throws RecognitionException {
		Value_unitContext _localctx = new Value_unitContext(_ctx, getState());
		enterRule(_localctx, 64, RULE_value_unit);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(239);
			match(OPEN_VALUE);
			setState(240);
			match(NUMBER);
			setState(241);
			match(CLOSE_VALUE);
			setState(242);
			match(OPEN_UNIT);
			setState(243);
			match(UNIT);
			setState(244);
			match(CLOSE_UNIT);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class SegmentsContext extends ParserRuleContext {
		public TerminalNode OPEN_SEGMENTS() { return getToken(FlightParser_XML.OPEN_SEGMENTS, 0); }
		public TerminalNode CLOSE_SEGMENTS() { return getToken(FlightParser_XML.CLOSE_SEGMENTS, 0); }
		public List<SegmentContext> segment() {
			return getRuleContexts(SegmentContext.class);
		}
		public SegmentContext segment(int i) {
			return getRuleContext(SegmentContext.class,i);
		}
		public SegmentsContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_segments; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterSegments(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitSegments(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitSegments(this);
			else return visitor.visitChildren(this);
		}
	}

	public final SegmentsContext segments() throws RecognitionException {
		SegmentsContext _localctx = new SegmentsContext(_ctx, getState());
		enterRule(_localctx, 66, RULE_segments);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(246);
			match(OPEN_SEGMENTS);
			setState(248); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(247);
				segment();
				}
				}
				setState(250); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==OPEN_SEGMENT );
			setState(252);
			match(CLOSE_SEGMENTS);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class SegmentContext extends ParserRuleContext {
		public TerminalNode OPEN_SEGMENT() { return getToken(FlightParser_XML.OPEN_SEGMENT, 0); }
		public Segment_modeContext segment_mode() {
			return getRuleContext(Segment_modeContext.class,0);
		}
		public StartContext start() {
			return getRuleContext(StartContext.class,0);
		}
		public EndContext end() {
			return getRuleContext(EndContext.class,0);
		}
		public TerminalNode CLOSE_SEGMENT() { return getToken(FlightParser_XML.CLOSE_SEGMENT, 0); }
		public SegmentContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_segment; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterSegment(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitSegment(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitSegment(this);
			else return visitor.visitChildren(this);
		}
	}

	public final SegmentContext segment() throws RecognitionException {
		SegmentContext _localctx = new SegmentContext(_ctx, getState());
		enterRule(_localctx, 68, RULE_segment);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(254);
			match(OPEN_SEGMENT);
			setState(255);
			segment_mode();
			setState(256);
			start();
			setState(257);
			end();
			setState(258);
			match(CLOSE_SEGMENT);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Segment_modeContext extends ParserRuleContext {
		public TerminalNode OPEN_MODE() { return getToken(FlightParser_XML.OPEN_MODE, 0); }
		public TerminalNode FLIGHT_MODE() { return getToken(FlightParser_XML.FLIGHT_MODE, 0); }
		public TerminalNode CLOSE_MODE() { return getToken(FlightParser_XML.CLOSE_MODE, 0); }
		public Segment_modeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_segment_mode; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterSegment_mode(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitSegment_mode(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitSegment_mode(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Segment_modeContext segment_mode() throws RecognitionException {
		Segment_modeContext _localctx = new Segment_modeContext(_ctx, getState());
		enterRule(_localctx, 70, RULE_segment_mode);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(260);
			match(OPEN_MODE);
			setState(261);
			match(FLIGHT_MODE);
			setState(262);
			match(CLOSE_MODE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class StartContext extends ParserRuleContext {
		public TerminalNode OPEN_START() { return getToken(FlightParser_XML.OPEN_START, 0); }
		public LatitudeContext latitude() {
			return getRuleContext(LatitudeContext.class,0);
		}
		public LongitudeContext longitude() {
			return getRuleContext(LongitudeContext.class,0);
		}
		public Segment_altitudeContext segment_altitude() {
			return getRuleContext(Segment_altitudeContext.class,0);
		}
		public TerminalNode CLOSE_START() { return getToken(FlightParser_XML.CLOSE_START, 0); }
		public StartContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_start; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterStart(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitStart(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitStart(this);
			else return visitor.visitChildren(this);
		}
	}

	public final StartContext start() throws RecognitionException {
		StartContext _localctx = new StartContext(_ctx, getState());
		enterRule(_localctx, 72, RULE_start);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(264);
			match(OPEN_START);
			setState(265);
			latitude();
			setState(266);
			longitude();
			setState(267);
			segment_altitude();
			setState(268);
			match(CLOSE_START);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class EndContext extends ParserRuleContext {
		public TerminalNode OPEN_END() { return getToken(FlightParser_XML.OPEN_END, 0); }
		public LatitudeContext latitude() {
			return getRuleContext(LatitudeContext.class,0);
		}
		public LongitudeContext longitude() {
			return getRuleContext(LongitudeContext.class,0);
		}
		public Segment_altitudeContext segment_altitude() {
			return getRuleContext(Segment_altitudeContext.class,0);
		}
		public TerminalNode CLOSE_END() { return getToken(FlightParser_XML.CLOSE_END, 0); }
		public EndContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_end; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterEnd(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitEnd(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitEnd(this);
			else return visitor.visitChildren(this);
		}
	}

	public final EndContext end() throws RecognitionException {
		EndContext _localctx = new EndContext(_ctx, getState());
		enterRule(_localctx, 74, RULE_end);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(270);
			match(OPEN_END);
			setState(271);
			latitude();
			setState(272);
			longitude();
			setState(273);
			segment_altitude();
			setState(274);
			match(CLOSE_END);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class LatitudeContext extends ParserRuleContext {
		public TerminalNode OPEN_LATITUDE() { return getToken(FlightParser_XML.OPEN_LATITUDE, 0); }
		public TerminalNode NUMBER() { return getToken(FlightParser_XML.NUMBER, 0); }
		public TerminalNode CLOSE_LATITUDE() { return getToken(FlightParser_XML.CLOSE_LATITUDE, 0); }
		public LatitudeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_latitude; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterLatitude(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitLatitude(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitLatitude(this);
			else return visitor.visitChildren(this);
		}
	}

	public final LatitudeContext latitude() throws RecognitionException {
		LatitudeContext _localctx = new LatitudeContext(_ctx, getState());
		enterRule(_localctx, 76, RULE_latitude);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(276);
			match(OPEN_LATITUDE);
			setState(277);
			match(NUMBER);
			setState(278);
			match(CLOSE_LATITUDE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class LongitudeContext extends ParserRuleContext {
		public TerminalNode OPEN_LONGITUDE() { return getToken(FlightParser_XML.OPEN_LONGITUDE, 0); }
		public TerminalNode NUMBER() { return getToken(FlightParser_XML.NUMBER, 0); }
		public TerminalNode CLOSE_LONGITUDE() { return getToken(FlightParser_XML.CLOSE_LONGITUDE, 0); }
		public LongitudeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_longitude; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterLongitude(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitLongitude(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitLongitude(this);
			else return visitor.visitChildren(this);
		}
	}

	public final LongitudeContext longitude() throws RecognitionException {
		LongitudeContext _localctx = new LongitudeContext(_ctx, getState());
		enterRule(_localctx, 78, RULE_longitude);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(280);
			match(OPEN_LONGITUDE);
			setState(281);
			match(NUMBER);
			setState(282);
			match(CLOSE_LONGITUDE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Segment_altitudeContext extends ParserRuleContext {
		public TerminalNode OPEN_ALTITUDE() { return getToken(FlightParser_XML.OPEN_ALTITUDE, 0); }
		public Quantity_unitContext quantity_unit() {
			return getRuleContext(Quantity_unitContext.class,0);
		}
		public TerminalNode CLOSE_ALTITUDE() { return getToken(FlightParser_XML.CLOSE_ALTITUDE, 0); }
		public Segment_altitudeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_segment_altitude; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterSegment_altitude(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitSegment_altitude(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitSegment_altitude(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Segment_altitudeContext segment_altitude() throws RecognitionException {
		Segment_altitudeContext _localctx = new Segment_altitudeContext(_ctx, getState());
		enterRule(_localctx, 80, RULE_segment_altitude);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(284);
			match(OPEN_ALTITUDE);
			setState(285);
			quantity_unit();
			setState(286);
			match(CLOSE_ALTITUDE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class Quantity_unitContext extends ParserRuleContext {
		public TerminalNode OPEN_QUANTITY() { return getToken(FlightParser_XML.OPEN_QUANTITY, 0); }
		public TerminalNode NUMBER() { return getToken(FlightParser_XML.NUMBER, 0); }
		public TerminalNode CLOSE_QUANTITY() { return getToken(FlightParser_XML.CLOSE_QUANTITY, 0); }
		public TerminalNode OPEN_UNIT() { return getToken(FlightParser_XML.OPEN_UNIT, 0); }
		public TerminalNode UNIT() { return getToken(FlightParser_XML.UNIT, 0); }
		public TerminalNode CLOSE_UNIT() { return getToken(FlightParser_XML.CLOSE_UNIT, 0); }
		public Quantity_unitContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_quantity_unit; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).enterQuantity_unit(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof FlightParser_XMLListener ) ((FlightParser_XMLListener)listener).exitQuantity_unit(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof FlightParser_XMLVisitor ) return ((FlightParser_XMLVisitor<? extends T>)visitor).visitQuantity_unit(this);
			else return visitor.visitChildren(this);
		}
	}

	public final Quantity_unitContext quantity_unit() throws RecognitionException {
		Quantity_unitContext _localctx = new Quantity_unitContext(_ctx, getState());
		enterRule(_localctx, 82, RULE_quantity_unit);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(288);
			match(OPEN_QUANTITY);
			setState(289);
			match(NUMBER);
			setState(290);
			match(CLOSE_QUANTITY);
			setState(291);
			match(OPEN_UNIT);
			setState(292);
			match(UNIT);
			setState(293);
			match(CLOSE_UNIT);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	public static final String _serializedATN =
		"\u0004\u0001z\u0128\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002"+
		"\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0002"+
		"\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007\u0002"+
		"\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b\u0007\u000b\u0002"+
		"\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e\u0002\u000f\u0007\u000f"+
		"\u0002\u0010\u0007\u0010\u0002\u0011\u0007\u0011\u0002\u0012\u0007\u0012"+
		"\u0002\u0013\u0007\u0013\u0002\u0014\u0007\u0014\u0002\u0015\u0007\u0015"+
		"\u0002\u0016\u0007\u0016\u0002\u0017\u0007\u0017\u0002\u0018\u0007\u0018"+
		"\u0002\u0019\u0007\u0019\u0002\u001a\u0007\u001a\u0002\u001b\u0007\u001b"+
		"\u0002\u001c\u0007\u001c\u0002\u001d\u0007\u001d\u0002\u001e\u0007\u001e"+
		"\u0002\u001f\u0007\u001f\u0002 \u0007 \u0002!\u0007!\u0002\"\u0007\"\u0002"+
		"#\u0007#\u0002$\u0007$\u0002%\u0007%\u0002&\u0007&\u0002\'\u0007\'\u0002"+
		"(\u0007(\u0002)\u0007)\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001"+
		"\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0003\u0001\u0003"+
		"\u0001\u0003\u0001\u0003\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004"+
		"\u0001\u0004\u0001\u0004\u0001\u0005\u0001\u0005\u0001\u0005\u0001\u0005"+
		"\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0007"+
		"\u0001\u0007\u0001\u0007\u0001\u0007\u0001\u0007\u0001\b\u0001\b\u0001"+
		"\b\u0001\b\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0001\n\u0001"+
		"\n\u0001\n\u0001\n\u0001\u000b\u0001\u000b\u0001\u000b\u0001\u000b\u0001"+
		"\f\u0001\f\u0001\f\u0001\f\u0001\r\u0001\r\u0004\r\u0093\b\r\u000b\r\f"+
		"\r\u0094\u0001\r\u0001\r\u0001\u000e\u0001\u000e\u0001\u000e\u0001\u000e"+
		"\u0001\u000e\u0003\u000e\u009e\b\u000e\u0001\u000e\u0001\u000e\u0001\u000e"+
		"\u0001\u000f\u0001\u000f\u0001\u000f\u0001\u000f\u0001\u000f\u0001\u0010"+
		"\u0001\u0010\u0001\u0010\u0001\u0010\u0001\u0011\u0001\u0011\u0001\u0011"+
		"\u0001\u0011\u0001\u0012\u0001\u0012\u0001\u0012\u0001\u0012\u0001\u0012"+
		"\u0001\u0012\u0001\u0013\u0001\u0013\u0004\u0013\u00b8\b\u0013\u000b\u0013"+
		"\f\u0013\u00b9\u0001\u0013\u0001\u0013\u0001\u0014\u0001\u0014\u0004\u0014"+
		"\u00c0\b\u0014\u000b\u0014\f\u0014\u00c1\u0001\u0014\u0001\u0014\u0001"+
		"\u0015\u0001\u0015\u0001\u0015\u0001\u0015\u0001\u0016\u0001\u0016\u0001"+
		"\u0017\u0001\u0017\u0001\u0018\u0001\u0018\u0001\u0018\u0001\u0018\u0001"+
		"\u0018\u0001\u0019\u0001\u0019\u0001\u0019\u0001\u0019\u0001\u0019\u0001"+
		"\u001a\u0001\u001a\u0001\u001a\u0001\u001a\u0001\u001b\u0001\u001b\u0001"+
		"\u001b\u0001\u001b\u0001\u001c\u0001\u001c\u0001\u001c\u0001\u001c\u0001"+
		"\u001d\u0001\u001d\u0001\u001d\u0001\u001d\u0001\u001e\u0001\u001e\u0001"+
		"\u001e\u0001\u001e\u0001\u001f\u0001\u001f\u0001\u001f\u0001\u001f\u0001"+
		" \u0001 \u0001 \u0001 \u0001 \u0001 \u0001 \u0001!\u0001!\u0004!\u00f9"+
		"\b!\u000b!\f!\u00fa\u0001!\u0001!\u0001\"\u0001\"\u0001\"\u0001\"\u0001"+
		"\"\u0001\"\u0001#\u0001#\u0001#\u0001#\u0001$\u0001$\u0001$\u0001$\u0001"+
		"$\u0001$\u0001%\u0001%\u0001%\u0001%\u0001%\u0001%\u0001&\u0001&\u0001"+
		"&\u0001&\u0001\'\u0001\'\u0001\'\u0001\'\u0001(\u0001(\u0001(\u0001(\u0001"+
		")\u0001)\u0001)\u0001)\u0001)\u0001)\u0001)\u0001)\u0000\u0000*\u0000"+
		"\u0002\u0004\u0006\b\n\f\u000e\u0010\u0012\u0014\u0016\u0018\u001a\u001c"+
		"\u001e \"$&(*,.02468:<>@BDFHJLNPR\u0000\u0001\u0001\u0000\u0001\u0002"+
		"\u0102\u0000T\u0001\u0000\u0000\u0000\u0002W\u0001\u0000\u0000\u0000\u0004"+
		"^\u0001\u0000\u0000\u0000\u0006b\u0001\u0000\u0000\u0000\bf\u0001\u0000"+
		"\u0000\u0000\nl\u0001\u0000\u0000\u0000\fp\u0001\u0000\u0000\u0000\u000e"+
		"u\u0001\u0000\u0000\u0000\u0010z\u0001\u0000\u0000\u0000\u0012~\u0001"+
		"\u0000\u0000\u0000\u0014\u0084\u0001\u0000\u0000\u0000\u0016\u0088\u0001"+
		"\u0000\u0000\u0000\u0018\u008c\u0001\u0000\u0000\u0000\u001a\u0090\u0001"+
		"\u0000\u0000\u0000\u001c\u0098\u0001\u0000\u0000\u0000\u001e\u00a2\u0001"+
		"\u0000\u0000\u0000 \u00a7\u0001\u0000\u0000\u0000\"\u00ab\u0001\u0000"+
		"\u0000\u0000$\u00af\u0001\u0000\u0000\u0000&\u00b5\u0001\u0000\u0000\u0000"+
		"(\u00bd\u0001\u0000\u0000\u0000*\u00c5\u0001\u0000\u0000\u0000,\u00c9"+
		"\u0001\u0000\u0000\u0000.\u00cb\u0001\u0000\u0000\u00000\u00cd\u0001\u0000"+
		"\u0000\u00002\u00d2\u0001\u0000\u0000\u00004\u00d7\u0001\u0000\u0000\u0000"+
		"6\u00db\u0001\u0000\u0000\u00008\u00df\u0001\u0000\u0000\u0000:\u00e3"+
		"\u0001\u0000\u0000\u0000<\u00e7\u0001\u0000\u0000\u0000>\u00eb\u0001\u0000"+
		"\u0000\u0000@\u00ef\u0001\u0000\u0000\u0000B\u00f6\u0001\u0000\u0000\u0000"+
		"D\u00fe\u0001\u0000\u0000\u0000F\u0104\u0001\u0000\u0000\u0000H\u0108"+
		"\u0001\u0000\u0000\u0000J\u010e\u0001\u0000\u0000\u0000L\u0114\u0001\u0000"+
		"\u0000\u0000N\u0118\u0001\u0000\u0000\u0000P\u011c\u0001\u0000\u0000\u0000"+
		"R\u0120\u0001\u0000\u0000\u0000TU\u0003\u0002\u0001\u0000UV\u0005\u0000"+
		"\u0000\u0001V\u0001\u0001\u0000\u0000\u0000WX\u00054\u0000\u0000XY\u0003"+
		"\u0004\u0002\u0000YZ\u0003\u0006\u0003\u0000Z[\u0003\b\u0004\u0000[\\"+
		"\u0003\u001a\r\u0000\\]\u00055\u0000\u0000]\u0003\u0001\u0000\u0000\u0000"+
		"^_\u00056\u0000\u0000_`\u0005\u0001\u0000\u0000`a\u00057\u0000\u0000a"+
		"\u0005\u0001\u0000\u0000\u0000bc\u00058\u0000\u0000cd\u0005\u0004\u0000"+
		"\u0000de\u00059\u0000\u0000e\u0007\u0001\u0000\u0000\u0000fg\u0005:\u0000"+
		"\u0000gh\u0003\n\u0005\u0000hi\u0003\f\u0006\u0000ij\u0003\u000e\u0007"+
		"\u0000jk\u0005;\u0000\u0000k\t\u0001\u0000\u0000\u0000lm\u0005<\u0000"+
		"\u0000mn\u0007\u0000\u0000\u0000no\u0005=\u0000\u0000o\u000b\u0001\u0000"+
		"\u0000\u0000pq\u0005>\u0000\u0000qr\u0003\u0010\b\u0000rs\u0003\u0012"+
		"\t\u0000st\u0005?\u0000\u0000t\r\u0001\u0000\u0000\u0000uv\u0005@\u0000"+
		"\u0000vw\u0003\u0010\b\u0000wx\u0003\u0012\t\u0000xy\u0005A\u0000\u0000"+
		"y\u000f\u0001\u0000\u0000\u0000z{\u0005B\u0000\u0000{|\u0005\u0007\u0000"+
		"\u0000|}\u0005C\u0000\u0000}\u0011\u0001\u0000\u0000\u0000~\u007f\u0005"+
		"D\u0000\u0000\u007f\u0080\u0003\u0014\n\u0000\u0080\u0081\u0003\u0016"+
		"\u000b\u0000\u0081\u0082\u0003\u0018\f\u0000\u0082\u0083\u0005E\u0000"+
		"\u0000\u0083\u0013\u0001\u0000\u0000\u0000\u0084\u0085\u0005F\u0000\u0000"+
		"\u0085\u0086\u0005\u0005\u0000\u0000\u0086\u0087\u0005G\u0000\u0000\u0087"+
		"\u0015\u0001\u0000\u0000\u0000\u0088\u0089\u0005H\u0000\u0000\u0089\u008a"+
		"\u0005\u0006\u0000\u0000\u008a\u008b\u0005I\u0000\u0000\u008b\u0017\u0001"+
		"\u0000\u0000\u0000\u008c\u008d\u0005J\u0000\u0000\u008d\u008e\u0005\b"+
		"\u0000\u0000\u008e\u008f\u0005K\u0000\u0000\u008f\u0019\u0001\u0000\u0000"+
		"\u0000\u0090\u0092\u0005L\u0000\u0000\u0091\u0093\u0003\u001c\u000e\u0000"+
		"\u0092\u0091\u0001\u0000\u0000\u0000\u0093\u0094\u0001\u0000\u0000\u0000"+
		"\u0094\u0092\u0001\u0000\u0000\u0000\u0094\u0095\u0001\u0000\u0000\u0000"+
		"\u0095\u0096\u0001\u0000\u0000\u0000\u0096\u0097\u0005M\u0000\u0000\u0097"+
		"\u001b\u0001\u0000\u0000\u0000\u0098\u0099\u0005N\u0000\u0000\u0099\u009a"+
		"\u0003\f\u0006\u0000\u009a\u009b\u0003\u000e\u0007\u0000\u009b\u009d\u0003"+
		"\u001e\u000f\u0000\u009c\u009e\u0003$\u0012\u0000\u009d\u009c\u0001\u0000"+
		"\u0000\u0000\u009d\u009e\u0001\u0000\u0000\u0000\u009e\u009f\u0001\u0000"+
		"\u0000\u0000\u009f\u00a0\u0003B!\u0000\u00a0\u00a1\u0005O\u0000\u0000"+
		"\u00a1\u001d\u0001\u0000\u0000\u0000\u00a2\u00a3\u0005P\u0000\u0000\u00a3"+
		"\u00a4\u0003 \u0010\u0000\u00a4\u00a5\u0003\"\u0011\u0000\u00a5\u00a6"+
		"\u0005Q\u0000\u0000\u00a6\u001f\u0001\u0000\u0000\u0000\u00a7\u00a8\u0005"+
		"R\u0000\u0000\u00a8\u00a9\u0005\u0003\u0000\u0000\u00a9\u00aa\u0005S\u0000"+
		"\u0000\u00aa!\u0001\u0000\u0000\u0000\u00ab\u00ac\u0005T\u0000\u0000\u00ac"+
		"\u00ad\u0005\n\u0000\u0000\u00ad\u00ae\u0005U\u0000\u0000\u00ae#\u0001"+
		"\u0000\u0000\u0000\u00af\u00b0\u0005V\u0000\u0000\u00b0\u00b1\u0003&\u0013"+
		"\u0000\u00b1\u00b2\u0003(\u0014\u0000\u00b2\u00b3\u0003*\u0015\u0000\u00b3"+
		"\u00b4\u0005W\u0000\u0000\u00b4%\u0001\u0000\u0000\u0000\u00b5\u00b7\u0005"+
		"X\u0000\u0000\u00b6\u00b8\u0003,\u0016\u0000\u00b7\u00b6\u0001\u0000\u0000"+
		"\u0000\u00b8\u00b9\u0001\u0000\u0000\u0000\u00b9\u00b7\u0001\u0000\u0000"+
		"\u0000\u00b9\u00ba\u0001\u0000\u0000\u0000\u00ba\u00bb\u0001\u0000\u0000"+
		"\u0000\u00bb\u00bc\u0005Y\u0000\u0000\u00bc\'\u0001\u0000\u0000\u0000"+
		"\u00bd\u00bf\u0005Z\u0000\u0000\u00be\u00c0\u0003.\u0017\u0000\u00bf\u00be"+
		"\u0001\u0000\u0000\u0000\u00c0\u00c1\u0001\u0000\u0000\u0000\u00c1\u00bf"+
		"\u0001\u0000\u0000\u0000\u00c1\u00c2\u0001\u0000\u0000\u0000\u00c2\u00c3"+
		"\u0001\u0000\u0000\u0000\u00c3\u00c4\u0005[\u0000\u0000\u00c4)\u0001\u0000"+
		"\u0000\u0000\u00c5\u00c6\u0005\\\u0000\u0000\u00c6\u00c7\u0003:\u001d"+
		"\u0000\u00c7\u00c8\u0005]\u0000\u0000\u00c8+\u0001\u0000\u0000\u0000\u00c9"+
		"\u00ca\u00030\u0018\u0000\u00ca-\u0001\u0000\u0000\u0000\u00cb\u00cc\u0003"+
		"2\u0019\u0000\u00cc/\u0001\u0000\u0000\u0000\u00cd\u00ce\u0005^\u0000"+
		"\u0000\u00ce\u00cf\u00034\u001a\u0000\u00cf\u00d0\u0003<\u001e\u0000\u00d0"+
		"\u00d1\u0005_\u0000\u0000\u00d11\u0001\u0000\u0000\u0000\u00d2\u00d3\u0005"+
		"^\u0000\u0000\u00d3\u00d4\u00034\u001a\u0000\u00d4\u00d5\u0003>\u001f"+
		"\u0000\u00d5\u00d6\u0005_\u0000\u0000\u00d63\u0001\u0000\u0000\u0000\u00d7"+
		"\u00d8\u00036\u001b\u0000\u00d8\u00d9\u00038\u001c\u0000\u00d9\u00da\u0003"+
		":\u001d\u0000\u00da5\u0001\u0000\u0000\u0000\u00db\u00dc\u0005`\u0000"+
		"\u0000\u00dc\u00dd\u0003@ \u0000\u00dd\u00de\u0005a\u0000\u0000\u00de"+
		"7\u0001\u0000\u0000\u0000\u00df\u00e0\u0005b\u0000\u0000\u00e0\u00e1\u0005"+
		"\u0003\u0000\u0000\u00e1\u00e2\u0005c\u0000\u0000\u00e29\u0001\u0000\u0000"+
		"\u0000\u00e3\u00e4\u0005d\u0000\u0000\u00e4\u00e5\u0003@ \u0000\u00e5"+
		"\u00e6\u0005e\u0000\u0000\u00e6;\u0001\u0000\u0000\u0000\u00e7\u00e8\u0005"+
		"f\u0000\u0000\u00e8\u00e9\u0003@ \u0000\u00e9\u00ea\u0005g\u0000\u0000"+
		"\u00ea=\u0001\u0000\u0000\u0000\u00eb\u00ec\u0005h\u0000\u0000\u00ec\u00ed"+
		"\u0003@ \u0000\u00ed\u00ee\u0005i\u0000\u0000\u00ee?\u0001\u0000\u0000"+
		"\u0000\u00ef\u00f0\u0005j\u0000\u0000\u00f0\u00f1\u0005\u0003\u0000\u0000"+
		"\u00f1\u00f2\u0005k\u0000\u0000\u00f2\u00f3\u0005T\u0000\u0000\u00f3\u00f4"+
		"\u0005\n\u0000\u0000\u00f4\u00f5\u0005U\u0000\u0000\u00f5A\u0001\u0000"+
		"\u0000\u0000\u00f6\u00f8\u0005l\u0000\u0000\u00f7\u00f9\u0003D\"\u0000"+
		"\u00f8\u00f7\u0001\u0000\u0000\u0000\u00f9\u00fa\u0001\u0000\u0000\u0000"+
		"\u00fa\u00f8\u0001\u0000\u0000\u0000\u00fa\u00fb\u0001\u0000\u0000\u0000"+
		"\u00fb\u00fc\u0001\u0000\u0000\u0000\u00fc\u00fd\u0005m\u0000\u0000\u00fd"+
		"C\u0001\u0000\u0000\u0000\u00fe\u00ff\u0005n\u0000\u0000\u00ff\u0100\u0003"+
		"F#\u0000\u0100\u0101\u0003H$\u0000\u0101\u0102\u0003J%\u0000\u0102\u0103"+
		"\u0005o\u0000\u0000\u0103E\u0001\u0000\u0000\u0000\u0104\u0105\u0005p"+
		"\u0000\u0000\u0105\u0106\u0005\t\u0000\u0000\u0106\u0107\u0005q\u0000"+
		"\u0000\u0107G\u0001\u0000\u0000\u0000\u0108\u0109\u0005r\u0000\u0000\u0109"+
		"\u010a\u0003L&\u0000\u010a\u010b\u0003N\'\u0000\u010b\u010c\u0003P(\u0000"+
		"\u010c\u010d\u0005s\u0000\u0000\u010dI\u0001\u0000\u0000\u0000\u010e\u010f"+
		"\u0005t\u0000\u0000\u010f\u0110\u0003L&\u0000\u0110\u0111\u0003N\'\u0000"+
		"\u0111\u0112\u0003P(\u0000\u0112\u0113\u0005u\u0000\u0000\u0113K\u0001"+
		"\u0000\u0000\u0000\u0114\u0115\u0005v\u0000\u0000\u0115\u0116\u0005\u0003"+
		"\u0000\u0000\u0116\u0117\u0005w\u0000\u0000\u0117M\u0001\u0000\u0000\u0000"+
		"\u0118\u0119\u0005x\u0000\u0000\u0119\u011a\u0005\u0003\u0000\u0000\u011a"+
		"\u011b\u0005y\u0000\u0000\u011bO\u0001\u0000\u0000\u0000\u011c\u011d\u0005"+
		"`\u0000\u0000\u011d\u011e\u0003R)\u0000\u011e\u011f\u0005a\u0000\u0000"+
		"\u011fQ\u0001\u0000\u0000\u0000\u0120\u0121\u0005R\u0000\u0000\u0121\u0122"+
		"\u0005\u0003\u0000\u0000\u0122\u0123\u0005S\u0000\u0000\u0123\u0124\u0005"+
		"T\u0000\u0000\u0124\u0125\u0005\n\u0000\u0000\u0125\u0126\u0005U\u0000"+
		"\u0000\u0126S\u0001\u0000\u0000\u0000\u0005\u0094\u009d\u00b9\u00c1\u00fa";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}