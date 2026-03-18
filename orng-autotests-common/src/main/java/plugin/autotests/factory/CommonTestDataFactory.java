package plugin.autotests.factory;

import java.util.Map;

import plugin.autotests.auth.util.AuthRole;

public interface CommonTestDataFactory {

    Map<AuthRole, Credentials> credentials();

    String officeIdByAdmin1();

    String officeIdByAdmin2();

    String regionManager1Id();

    String year();

    String month();

    String user01Id();

    String gp39Id();

    Long gpWithCollisionsId();

    String regionIdByRm();

    String userWithAbsencesId();

    String gpWithAbsencesId();

    record Credentials(String username, String password) {

    }

}
