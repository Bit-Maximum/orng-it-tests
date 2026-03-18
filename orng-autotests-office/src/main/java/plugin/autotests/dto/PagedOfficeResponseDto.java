package plugin.autotests.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PagedOfficeResponseDto {

    private List<OfficeDto> content;

    private PageMetadataDto page;

}
