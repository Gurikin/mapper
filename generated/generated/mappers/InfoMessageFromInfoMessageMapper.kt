package generated.mappers

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.springframework.stereotype.Component

@Mapper(componentModel = "spring")
@Component
interface InfoMessageFromInfoMessageMapper : ImmutableMapper<InfoMessage, InfoMessage> {
    // asdfasdfasdf
    @Mapping(target = "code", source = "message")
    @Mapping(target = "nest", source = "nest")
    @Mapping(target = "message", source = "nestedMessageField2")
    override fun map(source: InfoMessage?): InfoMessage?
}
