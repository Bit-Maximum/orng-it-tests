package plugin.autotests.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageMetadataDto {

    private Integer size;

    private Integer number;

    private Long totalElements;

    private Integer totalPages;

}
