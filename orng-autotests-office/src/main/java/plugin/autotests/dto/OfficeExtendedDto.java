package plugin.autotests.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OfficeExtendedDto extends OfficeDto {

    private List<WorkingHoursDto> workingHours;

}
