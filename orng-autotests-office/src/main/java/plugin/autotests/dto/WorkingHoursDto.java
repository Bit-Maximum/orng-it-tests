package plugin.autotests.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkingHoursDto {

    private Integer dayOfWeek;

    private String startsOn;

    private String endsOn;

}
