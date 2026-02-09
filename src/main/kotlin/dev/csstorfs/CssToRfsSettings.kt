package dev.csstorfs

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@State(
    name = "dev.csstorfs.CssToRfsSettings",
    storages = [Storage("CssToRfsSettings.xml")]
)
class CssToRfsSettings : PersistentStateComponent<CssToRfsSettings.State> {

    companion object {
        val DEFAULT_PROPERTIES: Set<String> = linkedSetOf(
            "padding",
            "padding-top",
            "padding-right",
            "padding-bottom",
            "padding-left",
            "padding-inline",
            "padding-inline-start",
            "padding-inline-end",
            "padding-block",
            "padding-block-start",
            "padding-block-end",
            "margin",
            "margin-top",
            "margin-right",
            "margin-bottom",
            "margin-left",
            "margin-inline",
            "margin-inline-start",
            "margin-inline-end",
            "margin-block",
            "margin-block-start",
            "margin-block-end",
            "gap",
            "row-gap",
            "column-gap",
        )

        fun getInstance(): CssToRfsSettings {
            return ApplicationManager.getApplication().getService(CssToRfsSettings::class.java)
        }
    }

    data class State(
        var additionalProperties: MutableList<String> = mutableListOf(),
        var excludedProperties: MutableList<String> = mutableListOf(),
    )

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    var additionalProperties: List<String>
        get() = state.additionalProperties
        set(value) {
            state.additionalProperties = value.toMutableList()
        }

    var excludedProperties: List<String>
        get() = state.excludedProperties
        set(value) {
            state.excludedProperties = value.toMutableList()
        }

    /**
     * Returns the effective set of CSS properties that should be transformed.
     * This is: DEFAULT_PROPERTIES + additionalProperties - excludedProperties
     */
    fun getEffectiveProperties(): Set<String> {
        val effective = DEFAULT_PROPERTIES.toMutableSet()
        effective.addAll(state.additionalProperties.map { it.trim().lowercase() }.filter { it.isNotEmpty() })
        effective.removeAll(state.excludedProperties.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet())
        return effective
    }
}
