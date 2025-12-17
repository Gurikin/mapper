package generated.mappers

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Named
import org.springframework.stereotype.Component

@Mapper(componentModel = "spring")
@Component
interface NotifyMessageFromInfoMessageMapper : ImmutableMapper<InfoMessage, NotifyMessage> {
    @Mapping(target = "notifyMessageId", ignore = true)
    @Mapping(target = "notifyId", source = "code")
    @Mapping(target = "message", source = "message")
    @Mapping(target = "rawData", source = "nest")
    override fun map(source: InfoMessage?): NotifyMessage?

    @Mapping(target = "nestedNotifyDtoId", ignore = true)
    @Mapping(target = "notifyField1", source = "nestedMessageField1")
    @Mapping(
        target = "isNeedSomething",
        source = "nestedMessageField2",
        qualifiedByName = "RawDataIsNeedSomethingFromNestNestedMessageField2"
    )
    fun rawDataFromnest(source: NestedMessageDto?): NestedNotifyDto?

    @Named("RawDataIsNeedSomethingFromNestNestedMessageField2")
    fun RawDataIsNeedSomethingFromNestNestedMessageField2(source: string?): boolean? {
        // Дополнительная логика isNeedSomething -> nestedMessageField2
        return null // TODO: Реализуйте кастомную логику
    }
}
