package plugin.autotests.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OfficeDto {

    private Long id;

    private String code;

    private String name;

    private String address;

    private Long cityId;

    private Long regionId;

    private Long headId;

}
