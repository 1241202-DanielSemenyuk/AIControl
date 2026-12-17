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
package eapli.aisafe.usermanagement.domain;

import eapli.framework.infrastructure.authz.domain.model.Role;

/**
 * TODO you must adpat this enum to the roles that make sense for your
 * application.
 * 
 * @author Paulo Gandra Sousa
 *
 */
public final class AiSafeRoles {
	public static final Role ADMIN = Role.valueOf("ADMIN");
	public static final Role BACKOFFICE_OPERATOR = Role.valueOf("BACKOFFICE_OPERATOR");
	public static final Role AIR_TRANSPORT_COMPANY_COLLABORATOR = Role.valueOf("AIR_TRANSPORT_COMPANY_COLLABORATOR");
	public static final Role PILOT = Role.valueOf("PILOT");
	public static final Role FLIGHT_CONTROL_OPERATOR = Role.valueOf("FLIGHT_CONTROL_OPERATOR");
	public static final Role WEATHER_PERSON = Role.valueOf("WEATHER_PERSON");
	public static final Role FLIGHT_CONTROL_ENTITY = Role.valueOf("FLIGHT_CONTROL_ENTITY");
	/**
	 * get available role types for adding new users
	 *
	 * @return
	 */
	public static Role[] nonUserValues() {
		return new Role[] { ADMIN, BACKOFFICE_OPERATOR };
	}

	public static Role[] userValues() {
		return new Role[] { FLIGHT_CONTROL_OPERATOR, AIR_TRANSPORT_COMPANY_COLLABORATOR};
	}

	public static boolean isCollaborator(final Role role) {
		return isExternalRole(role);
	}

	public static boolean isExternalRole(final Role role) {
		if (role == null) {
			return false;
		}

		return AIR_TRANSPORT_COMPANY_COLLABORATOR.equals(role)
				|| PILOT.equals(role)
				|| WEATHER_PERSON.equals(role);
	}

	public static boolean isInternalRole(final Role role) {
		if (role == null) {
			return false;
		}

		return ADMIN.equals(role)
				|| BACKOFFICE_OPERATOR.equals(role)
				|| FLIGHT_CONTROL_OPERATOR.equals(role);
	}

    public static Role valueOf(final String value) {
        if (value == null) {
            return null;
        }

        return switch (value) {
            case "ADMIN" -> ADMIN;
            case "BACKOFFICE_OPERATOR" -> BACKOFFICE_OPERATOR;
            case "AIR_TRANSPORT_COMPANY_COLLABORATOR" -> AIR_TRANSPORT_COMPANY_COLLABORATOR;
            case "PILOT" -> PILOT;
            case "FLIGHT_CONTROL_OPERATOR" -> FLIGHT_CONTROL_OPERATOR;
            case "WEATHER_PERSON" -> WEATHER_PERSON;
            default -> null;
        };
    }
}
