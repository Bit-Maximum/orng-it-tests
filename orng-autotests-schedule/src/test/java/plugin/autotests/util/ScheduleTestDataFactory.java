package plugin.autotests.util;

import java.time.*;
import java.util.*;

import com.fasterxml.jackson.databind.*;
import org.springframework.stereotype.*;

@Component
public class ScheduleTestDataFactory {

    private static final Random random = new Random();

    public int getRandomCount(int max) {
        return random.nextInt(max) + 1;
    }

    public List<Long> getRandomEmployeeId(JsonNode shifts) {

        List<Long> ids = new ArrayList<>();

        for (JsonNode employee : shifts) {
            ids.add(employee.get("employeeId").asLong());
        }

        if (ids.isEmpty()) {
            throw new IllegalStateException("Список сотрудников, у которых есть смены пуст");
        }

        int count = getRandomCount(ids.size());

        Collections.shuffle(ids);
        return new ArrayList<>(ids.subList(0, count));
    }

    public Long getRandomOfficeId(JsonNode shifts) {

        List<Long> ids = new ArrayList<>();

        for (JsonNode employee : shifts) {
            for (JsonNode shift : employee.get("shifts")) {
                ids.add(shift.get("officeId").asLong());
            }
        }

        Collections.shuffle(ids);
        return ids.get(random.nextInt(ids.size()));
    }

    public String getRandomDate(JsonNode shifts) {

        List<String> dates = new ArrayList<>();

        for (JsonNode employee : shifts) {
            for (JsonNode shift : employee.get("shifts")) {
                dates.add(shift.get("scheduledOn").asText());
            }
        }

        Collections.shuffle(dates);

        return dates.get(random.nextInt(dates.size()));
    }

    public List<Long> getAnyShiftIdForEmployee(JsonNode shifts, long employeeId, boolean oneId) {
        List<Long> ids = new ArrayList<>();

        for (JsonNode employee : shifts) {
            if (employee.get("employeeId").asLong() == employeeId) {
                for (JsonNode shift : employee.get("shifts")) {
                    ids.add(shift.get("id").asLong());
                }
            }
        }

        if (ids.isEmpty()) {
            throw new IllegalStateException("Смены для сотрудника с id " + employeeId + " не найдены");
        }

        Collections.shuffle(ids);
        int count = getRandomCount(ids.size());

        if (oneId) {
            return new ArrayList<>(ids.subList(0, 1));
        } else {
            if (count == 1) {
                count = count + 1;
            }
            return new ArrayList<>(ids.subList(0, count));
        }
    }

    public List<Long> getShiftIdsFromScheduleResponse(
        JsonNode scheduleJson,
        long employeeId,
        boolean oneId
    ) {
        List<Long> ids = new ArrayList<>();

        JsonNode dataNode = scheduleJson.get("data");
        if (dataNode == null || !dataNode.isObject()) {
            throw new IllegalStateException("Неверная структура ответа: отсутствует поле data");
        }

        Iterator<Map.Entry<String, JsonNode>> fields = dataNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            JsonNode employeesArray = entry.getValue();

            for (JsonNode employee : employeesArray) {
                if (employee.get("id").asLong() == employeeId) {
                    JsonNode shifts = employee.get("shifts");
                    if (shifts != null && shifts.isArray()) {
                        for (JsonNode shift : shifts) {
                            ids.add(shift.get("id").asLong());
                        }
                    }
                    break;
                }
            }
        }

        if (ids.isEmpty()) {
            throw new IllegalStateException("Смены для сотрудника с id " + employeeId + " не найдены");
        }

        Collections.shuffle(ids);

        if (oneId == true) {
            return new ArrayList<>(ids.subList(0, 1));
        } else {
            int count = getRandomCount(ids.size());
            return new ArrayList<>(ids.subList(0, count));
        }
    }

    public Set<LocalDate> collectBusyDates(
        JsonNode scheduleJson,
        JsonNode shiftsJson,
        long employeeId
    ) {
        Set<LocalDate> busyDates = new HashSet<>();

        busyDates.addAll(collectAbsenceDatesFromSchedule(scheduleJson, employeeId));
        busyDates.addAll(collectShiftDatesFromShifts(shiftsJson));

        return busyDates;
    }

    public Set<LocalDate> collectAbsenceDatesFromSchedule(
        JsonNode scheduleJson,
        long employeeId
    ) {
        Set<LocalDate> busyDates = new HashSet<>();

        JsonNode dataNode = scheduleJson.path("data");
        if (dataNode.isMissingNode() || dataNode.isNull() || !dataNode.isObject()) {
            return busyDates;
        }

        Iterator<Map.Entry<String, JsonNode>> groups = dataNode.fields();
        while (groups.hasNext()) {
            Map.Entry<String, JsonNode> groupEntry = groups.next();
            JsonNode employeesNode = groupEntry.getValue();

            if (!employeesNode.isArray()) {
                continue;
            }

            for (JsonNode employeeNode : employeesNode) {
                if (employeeNode.path("id").asLong() == employeeId) {
                    collectAbsenceDates(employeeNode.path("absences"), busyDates);
                    return busyDates;
                }
            }
        }

        return busyDates;
    }

    public Set<LocalDate> collectShiftDatesFromShifts(JsonNode shiftsJson) {
        Set<LocalDate> busyDates = new HashSet<>();

        if (shiftsJson == null || shiftsJson.isMissingNode() || shiftsJson.isNull()) {
            return busyDates;
        }

        if (shiftsJson.isArray()) {
            for (JsonNode officeNode : shiftsJson) {
                collectShiftDates(officeNode.path("shifts"), busyDates);
            }
        } else if (shiftsJson.isObject()) {
            collectShiftDates(shiftsJson.path("shifts"), busyDates);
        }

        return busyDates;
    }

    private void collectShiftDates(JsonNode shiftsNode, Set<LocalDate> busyDates) {
        if (shiftsNode == null || shiftsNode.isMissingNode() || shiftsNode.isNull()) {
            return;
        }

        if (shiftsNode.isArray()) {
            for (JsonNode shift : shiftsNode) {
                addShiftDate(shift, busyDates);
            }
        } else if (shiftsNode.isObject()) {
            addShiftDate(shiftsNode, busyDates);
        }
    }

    private void collectAbsenceDates(JsonNode absencesNode, Set<LocalDate> busyDates) {
        if (absencesNode == null || absencesNode.isMissingNode() || absencesNode.isNull()) {
            return;
        }

        if (absencesNode.isArray()) {
            for (JsonNode absence : absencesNode) {
                addAbsenceDate(absence, busyDates);
            }
        } else if (absencesNode.isObject()) {
            addAbsenceDate(absencesNode, busyDates);
        }
    }

    private void addShiftDate(JsonNode shift, Set<LocalDate> busyDates) {
        JsonNode scheduledOn = shift.get("scheduledOn");
        if (scheduledOn != null && !scheduledOn.isNull()) {
            busyDates.add(LocalDate.parse(scheduledOn.asText()));
        }
    }

    private void addAbsenceDate(JsonNode absence, Set<LocalDate> busyDates) {
        JsonNode absentOn = absence.get("absentOn");
        if (absentOn != null && !absentOn.isNull()) {
            busyDates.add(LocalDate.parse(absentOn.asText()));
        }
    }

    public Set<Long> collectAbsenceIdsFromSchedule(
        JsonNode scheduleJson,
        long employeeId
    ) {
        Set<Long> absenceIds = new HashSet<>();

        JsonNode dataNode = scheduleJson.path("data");
        if (dataNode.isMissingNode() || dataNode.isNull() || !dataNode.isObject()) {
            return absenceIds;
        }

        Iterator<Map.Entry<String, JsonNode>> groups = dataNode.fields();
        while (groups.hasNext()) {
            Map.Entry<String, JsonNode> groupEntry = groups.next();
            JsonNode employeesNode = groupEntry.getValue();

            if (!employeesNode.isArray()) {
                continue;
            }

            for (JsonNode employeeNode : employeesNode) {
                if (employeeNode.path("id").asLong() == employeeId) {
                    collectAbsenceIds(employeeNode.path("absences"), absenceIds);
                    return absenceIds;
                }
            }
        }

        return absenceIds;
    }

    private void collectAbsenceIds(JsonNode absencesNode, Set<Long> absenceIds) {
        if (absencesNode == null || absencesNode.isMissingNode() || absencesNode.isNull()) {
            return;
        }

        if (absencesNode.isArray()) {
            for (JsonNode absence : absencesNode) {
                addAbsenceId(absence, absenceIds);
            }
        } else if (absencesNode.isObject()) {
            addAbsenceId(absencesNode, absenceIds);
        }
    }

    private void addAbsenceId(JsonNode absence, Set<Long> absenceIds) {
        JsonNode idNode = absence.get("id");
        if (idNode != null && !idNode.isNull()) {
            absenceIds.add(idNode.asLong());
        }
    }

}
