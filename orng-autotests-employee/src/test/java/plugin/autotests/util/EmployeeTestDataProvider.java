package plugin.autotests.util;

import java.util.stream.*;

import org.junit.jupiter.api.extension.*;
import org.junit.jupiter.params.provider.*;

public class EmployeeTestDataProvider {

    public static class EmployeeFilterProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(EmployeeTestDataFactory.EmployeeFilterParams.values())
                .map(param -> Arguments.of(
                    param.getParamName(), param.getExpectedStatus(), param.getDescription()));
        }

    }

    public static class ValidPaginationProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(EmployeeTestDataFactory.PaginationValidParams.values())
                .map(param -> Arguments.of(
                    param.getParamName(), param.getExpectedStatus(), param.getDescription()));
        }

    }

    public static class InvalidPaginationProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(EmployeeTestDataFactory.PaginationInvalidParams.values())
                .map(param -> Arguments.of(
                    param.getParamName(), param.getParamValue(),
                    param.getExpectedStatus(), param.getDescription()));
        }

    }

    public static class EmployeeValidSubstitutionGroupProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(EmployeeTestDataFactory.EmployeeValidSubstitutionGroup.values())
                .map(param -> Arguments.of(
                    param.getParamValues(), param.getExpectedStatus(), param.getDescription()));
        }

    }

    public static class EmployeeInvalidSubstitutionGroupProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(EmployeeTestDataFactory.EmployeeInvalidSubstitutionGroup.values())
                .map(param -> Arguments.of(
                    param.getParamValues(), param.getExpectedStatus(), param.getDescription()));
        }

    }

}
