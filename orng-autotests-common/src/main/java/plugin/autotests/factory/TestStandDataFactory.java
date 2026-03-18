package plugin.autotests.factory;

import java.util.Map;

import org.springframework.context.annotation.*;
import org.springframework.stereotype.*;

import plugin.autotests.auth.util.AuthRole;

@Component
@Profile("test")
public class TestStandDataFactory implements CommonTestDataFactory {

    private static final Map<AuthRole, Credentials> CREDENTIALS = Map.of(
        AuthRole.USER, new Credentials("user01", "12345678"),
        AuthRole.OFFICE_HEAD, new Credentials("admin1", "12345678"),
        AuthRole.REGION_MANAGER, new Credentials("region1", "12345678"),
        AuthRole.GP, new Credentials("user39", "12345678")
    );

    @Override
    public Map<AuthRole, Credentials> credentials() {
        return CREDENTIALS;
    }

    @Override
    public String officeIdByAdmin1() {
        return "1";
    }

    @Override
    public String officeIdByAdmin2() {
        return "2";
    }

    @Override
    public String regionManager1Id() {
        return "52";
    }

    @Override
    public String year() {
        return "2026";
    }

    @Override
    public String month() {
        return "3";
    }

    @Override
    public String user01Id() {
        return "3";
    }

    @Override
    public String gp39Id() {
        return "41";
    }

    @Override
    public Long gpWithCollisionsId() {
        return 48L;
    }

    @Override
    public String regionIdByRm() {
        return "1";
    }

    @Override
    public String userWithAbsencesId() {
        return "7";
    }

    @Override
    public String gpWithAbsencesId() {
        return "45";
    }

}
