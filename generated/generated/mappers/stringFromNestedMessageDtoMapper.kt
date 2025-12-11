package generated.mappers

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.springframework.stereotype.Component

@Mapper(componentModel = "spring")
@Component
interface stringFromNestedMessageDtoMapper :
    ImmutableMapper<NestedMessageDto, string> {

    // Дополнительная логика получения name из NestedMessageDto
    @Mapping(target = "name", source = "nest")
    override fun map(source: NestedMessageDto?): string?
}
