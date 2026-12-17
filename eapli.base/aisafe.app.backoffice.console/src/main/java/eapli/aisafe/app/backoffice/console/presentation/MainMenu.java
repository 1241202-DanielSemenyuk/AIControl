/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package eapli.aisafe.app.backoffice.console.presentation;

import eapli.aisafe.Application;
import eapli.aisafe.app.backoffice.console.presentation.aircraft.AddAircraftUI;
import eapli.aisafe.app.backoffice.console.presentation.pilot.AddPilotUI;
import eapli.aisafe.app.backoffice.console.presentation.pilot.ListPilotsRosterUI;
import eapli.aisafe.app.backoffice.console.presentation.pilot.RemovePilotUI;
import eapli.aisafe.app.backoffice.console.presentation.authz.*;
import eapli.aisafe.app.backoffice.console.presentation.authz.TestFlightPlanAction;
import eapli.aisafe.app.backoffice.console.presentation.collaborator.ListCustomerCollaboratorsAction;
import eapli.aisafe.app.common.console.presentation.authz.MyUserMenu;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.actions.Actions;
import eapli.framework.actions.menu.Menu;
import eapli.framework.actions.menu.MenuItem;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.ExitWithMessageAction;
import eapli.framework.presentation.console.ShowMessageAction;
import eapli.framework.presentation.console.menu.HorizontalMenuRenderer;
import eapli.framework.presentation.console.menu.MenuItemRenderer;
import eapli.framework.presentation.console.menu.MenuRenderer;
import eapli.framework.presentation.console.menu.VerticalMenuRenderer;

/**
 *
 * @author Paulo Gandra Sousa
 */
public class MainMenu extends AbstractUI {



	private static final String RETURN_LABEL = "Return ";

	private static final int EXIT_OPTION = 0;

	// USERS
	private static final int ADD_USER_OPTION = 1;
	private static final int LIST_USERS_OPTION = 2;
	private static final int DEACTIVATE_USER_OPTION = 3;

	// SETTINGS
	private static final int SET_KITCHEN_ALERT_LIMIT_OPTION = 1;

	// MAIN MENU
	private static final int MY_USER_OPTION = 1;
	private static final int USERS_OPTION = 2;
	private static final int SETTINGS_OPTION = 4;

	//AIR CONTROL AREA
	private static final int AIR_CONTROL_AREA_OPTION = 2;

	//AIR TRANSPORT COMPANY
	private static final int AIR_TRANSPORT_COMPANY_OPTION = 5;

	private static final int AIRPORT_OPTION = 1;

	private static final int CREATE_FLIGHT_ROUTE_OPTION = 4;

	private static final int ADD_PILOT_OPTION = 5;
	private static final int LIST_PILOTS_OPTION = 6;
	private static final int REMOVE_PILOT_OPTION = 7;

	//Weather Data
	private static final int WEATHER_DATA_OPTION = 1;
	private static final int BULK_WEATHER_DATA_OPTION = 2;


	//Engine Model
	private static final int ENGINE_MODEL_OPTION = 4;

	//Manufacturer
	private static final int MANUFACTURER_OPTION = 8;

	//Aircraft Model
	private static final int AIRCRAFT_MODEL_OPTION = 3;

	//Add customer collaborator
	private static final int ADD_CUSTOMER_COLLABORATOR_OPTION = 6;

	private static final int LIST_CUSTOMER_COLLABORATORS_OPTION = 7;

	//Aircraft
	private static final int DECOMMISSION_AIRCRAFT_OPTION = 2;

	private static final int ADD_AIRCRAFT_OPTION = 1;
	
	private static final int LIST_FLEET_OPTION = 3;

    private static final int CREATE_FLIGHT_PLAN_FROM_FILE = 2;
    private static final int CREATE_FLIGHT_PLAN = 1;

	//Flight Control Operator
	private static final int GENERATE_SIMULATION_REPORT_SUMMARY_OPTION = 1;
	private static final int GENERATE_MONTHLY_STATISTICS_REPORT_OPTION = 2;
	private static final int CONSULT_WEATHER_DATA_OPTION = 3;

    private static final String SEPARATOR_LABEL = "--------------";



	private final AuthorizationService authz = AuthzRegistry.authorizationService();

	@Override
	public boolean show() {
		drawFormTitle();
		return doShow();
	}

	/**
	 * @return true if the user selected the exit option
	 */
	@Override
	public boolean doShow() {
		final var menu = buildMainMenu();
		final MenuRenderer renderer;
		if (Application.settings().isMenuLayoutHorizontal()) {
			renderer = new HorizontalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
		} else {
			renderer = new VerticalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
		}
		return renderer.render();
	}

	@Override
	public String headline() {

		return authz.session().map(s -> "Backoffice [ @" + s.authenticatedUser().identity() + " ]")
				.orElse("Backoffice [ ==Anonymous== ]");
	}

	private Menu buildMainMenu() {
		final var mainMenu = new Menu();

		final Menu myUserMenu = new MyUserMenu();
		mainMenu.addSubMenu(MY_USER_OPTION, myUserMenu);

		if (!Application.settings().isMenuLayoutHorizontal()) {
			mainMenu.addItem(MenuItem.separator(SEPARATOR_LABEL));
		}


        final var usersMenu = buildUsersMenu();
        mainMenu.addSubMenu(USERS_OPTION, usersMenu);
        final var settingsMenu = buildAdminSettingsMenu();
        mainMenu.addSubMenu(SETTINGS_OPTION, settingsMenu);

		if (!Application.settings().isMenuLayoutHorizontal()) {
			mainMenu.addItem(MenuItem.separator(SEPARATOR_LABEL));
		}

		mainMenu.addItem(EXIT_OPTION, "Exit", new ExitWithMessageAction("Bye, Bye"));

		return mainMenu;
	}

	private Menu buildAdminSettingsMenu() {
		final var menu = new Menu("Settings >");

		menu.addItem(SET_KITCHEN_ALERT_LIMIT_OPTION, "Set kitchen alert limit",
				new ShowMessageAction("Not implemented yet"));
		menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);

		return menu;
	}

	private Menu buildUsersMenu() {
		final var menu = new Menu("Actions >");

		//ADMIN MENU
		if(authz.isAuthenticatedUserAuthorizedTo(AiSafeRoles.ADMIN)) {
			menu.addItem(ADD_USER_OPTION, "Add User", new RegisterUserUI()::show);
			menu.addItem(LIST_USERS_OPTION, "List all Users", new ListUsersAction());
			menu.addItem(DEACTIVATE_USER_OPTION, "Deactivate User", new DeactivateUserAction());
		}

		//BACKOFFICE OPERATOR MENU
		if(authz.isAuthenticatedUserAuthorizedTo(AiSafeRoles.BACKOFFICE_OPERATOR)) {

			menu.addItem(AIRPORT_OPTION, "Register An Airport", new CreateAirportUI()::show);
			menu.addItem(AIR_CONTROL_AREA_OPTION,"Create An Air Control Area", new CreateAirControlAreaUI()::show);
			menu.addItem(AIRCRAFT_MODEL_OPTION, "Register An Aircraft Model", new RegisterAircraftModelUI()::show);
			menu.addItem(ENGINE_MODEL_OPTION,"Create An Engine Model", new CreateEngineModelUI()::show);
			menu.addItem(AIR_TRANSPORT_COMPANY_OPTION, "Register An Air Transport Company", new RegisterAirTransportCompanyUI()::show);
			menu.addItem(ADD_CUSTOMER_COLLABORATOR_OPTION,"Register a new customer collaborator", new RegisterCollaboratorUI()::show);
			menu.addItem(MenuItem.of(LIST_CUSTOMER_COLLABORATORS_OPTION,"List Customer's Collaborators", new ListCustomerCollaboratorsAction()));
			menu.addItem(MANUFACTURER_OPTION, "Register Manufacturer", new RegisterManufacturerUI()::show);

		}

		//WEATHER PERSON MENU
		if(authz.isAuthenticatedUserAuthorizedTo(AiSafeRoles.WEATHER_PERSON)) {

			menu.addItem(WEATHER_DATA_OPTION, "Register Weather Data", new RegisterWeatherDataUI()::show);
			menu.addItem(BULK_WEATHER_DATA_OPTION, "Import Bulk Weather Data", new ImportBulkWeatherDataUI()::show);
			menu.addItem(CONSULT_WEATHER_DATA_OPTION, "Consult Weather Data", new ConsultWeatherDataUI()::show);

		}

		//ATCC MENU
		if(authz.isAuthenticatedUserAuthorizedTo(AiSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)) {

			menu.addItem(ADD_AIRCRAFT_OPTION, "Add Aircraft to Fleet", new AddAircraftUI()::show);
			menu.addItem(DECOMMISSION_AIRCRAFT_OPTION,"Decommission an aircraft", new DecommissionAircraftUI()::show);
			menu.addItem(LIST_FLEET_OPTION, "List Aircraft Fleet", new ListFleetUI()::show);
			menu.addItem(CREATE_FLIGHT_ROUTE_OPTION,"Create Flight Route", new CreateFlightRouteUI()::show);
			menu.addItem(ADD_PILOT_OPTION, "Add Pilot to Company Roster", new AddPilotUI()::show);
			menu.addItem(LIST_PILOTS_OPTION, "List Pilots Roster", new ListPilotsRosterUI()::show);
			menu.addItem(REMOVE_PILOT_OPTION, "Remove Pilot from Roster", new RemovePilotUI()::show);

		}

        //PILOT MENU
        if(authz.isAuthenticatedUserAuthorizedTo(AiSafeRoles.PILOT)){
            menu.addItem(CREATE_FLIGHT_PLAN, "Create Flight Plan", new CreateFlightPlanUI()::show);
            menu.addItem(CREATE_FLIGHT_PLAN_FROM_FILE, "Create Flight Plan From File", new CreateFlightPlanFromFileUI()::show);
            menu.addItem(CONSULT_WEATHER_DATA_OPTION, "Consult Weather Data", new ConsultWeatherDataUI()::show);
            menu.addItem(4, "Insert Weather Data in Flight Plan", new InsertWeatherDataUI()::show);
            menu.addItem(5, "Test/Validate Flight Plan", new TestFlightPlanAction());
        }

		//FLIGHT CONTROL OPERATOR MENU
		if(authz.isAuthenticatedUserAuthorizedTo(AiSafeRoles.FLIGHT_CONTROL_OPERATOR)) {
			menu.addItem(GENERATE_SIMULATION_REPORT_SUMMARY_OPTION,
					"Generate a summary of simulation reports",
					new GenerateSimulationSummaryUI()::show);
			menu.addItem(GENERATE_MONTHLY_STATISTICS_REPORT_OPTION,
					"Generate monthly statistics report",
					new GenerateMonthlyStatisticsReportUI()::show);
			menu.addItem(CONSULT_WEATHER_DATA_OPTION, "Consult Weather Data", new ConsultWeatherDataUI()::show);
		}

		menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);

		return menu;
	}

}
