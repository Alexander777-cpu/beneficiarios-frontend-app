# Reglas de ProGuard / R8 para BeneficiariosMobil (Release)

# Preservar atributos de serialización y anotaciones
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Preservar clases DTOs con @Serializable
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
    @kotlinx.serialization.Serializer *;
}
-keep class kotlinx.serialization.** { *; }
-keep class pe.upeu.beneficiarios.domain.model.** { *; }
-keep class pe.upeu.beneficiarios.db.** { *; }

# Preservar inyección de dependencias Koin
-keep class pe.upeu.beneficiarios.di.** { *; }
-keepclassmembers class pe.upeu.beneficiarios.presentation.viewmodel.** { *; }

# Preservar clientes Ktor
-keep class io.ktor.** { *; }

# Preservar runtime de SQLDelight
-keep class app.cash.sqldelight.** { *; }
