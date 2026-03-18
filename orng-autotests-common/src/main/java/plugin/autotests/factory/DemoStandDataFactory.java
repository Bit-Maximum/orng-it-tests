package plugin.autotests.factory;

import java.util.Map;

import org.springframework.context.annotation.*;
import org.springframework.stereotype.*;

import plugin.autotests.auth.util.AuthRole;

@Component
@Profile("demo")
public class DemoStandDataFactory implements CommonTestDataFactory {

    private static final Map<AuthRole, Credentials> CREDENTIALS = Map.of(
        AuthRole.USER, new Credentials("user1", "12345678"),
        AuthRole.OFFICE_HEAD, new Credentials("head1", "12345678"),
        AuthRole.REGION_MANAGER, new Credentials("region1", "12345678"),
        AuthRole.GP, new Credentials("sub1", "12345678")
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
        return "286";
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
        return "46";
    }

    @Override
    public String gp39Id() {
        return "260";
    }

    @Override
    public Long gpWithCollisionsId() {
        return 258L;
    }

    @Override
    public String regionIdByRm() {
        return "1";
    }

    @Override
    public String userWithAbsencesId() {
        return "166";
    }

    @Override
    public String gpWithAbsencesId() {
        return "268";
    }

}
