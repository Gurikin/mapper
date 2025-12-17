package generated.mappers

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.springframework.stereotype.Component
@Mapper(
    componentModel = "spring",
    uses = [
        NestedNotifyDtoFromNestedMessageDtoMapper
    ]
)
@Component
interface NotifyMessageFromInfoMessageMapper : ImmutableMapper<InfoMessage, NotifyMessage> {
    @Mapping(target = "notifyId", source = "code")
    @Mapping(target = "message", source = "message")
    @Mapping(target = "rawData", source = "nest")
    @Mapping(target = "nest.nestedMessageField1", source = "nest.nestedMessageField1")
    // additional logic
    @Mapping(target = "nest.nestedMessageField2", source = "nest.nestedMessageField2")
    override fun map(source: InfoMessage?): NotifyMessage?
}
