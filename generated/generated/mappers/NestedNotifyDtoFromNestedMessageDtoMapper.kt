package generated.mappers

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.springframework.stereotype.Component

@Mapper(componentModel = "spring")
@Component
interface NestedNotifyDtoFromNestedMessageDtoMapper : ImmutableMapper<NestedMessageDto, NestedNotifyDto> {

    override fun map(source: NestedMessageDto?): NestedNotifyDto?
}
