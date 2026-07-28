import org.gradle.api.Project

object Version {
    private const val DEFAULT_KUIKLY_VERSION = "2.15.0"
    private const val DEFAULT_KOTLIN_VERSION = "2.1.21"
    private const val DEFAULT_OHOS_KOTLIN_VERSION = "2.0.21-ohos"

    private fun property(project: Project, name: String, fallback: String): String {
        return project.findProperty(name)?.toString()
            ?: System.getProperty(name)
            ?: System.getenv(name)
            ?: fallback
    }

    fun getKuiklyVersion(project: Project): String {
        return "${property(project, "KUIKLY_VERSION", DEFAULT_KUIKLY_VERSION)}-" +
            property(project, "KOTLIN_VERSION", DEFAULT_KOTLIN_VERSION)
    }

    fun getKuiklyOhosVersion(project: Project): String {
        return "${property(project, "KUIKLY_VERSION", DEFAULT_KUIKLY_VERSION)}-" +
            property(project, "OHOS_KOTLIN_VERSION", DEFAULT_OHOS_KOTLIN_VERSION)
    }
}

