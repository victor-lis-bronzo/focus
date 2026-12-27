package dev.focus.app

import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Reads the merged manifest, so a permission brought by a library is caught too. */
@RunWith(RobolectricTestRunner::class)
class ManifestTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()

    // Expected test: architecture/T1
    @Test fun `asks for no permission that reaches the network`() {
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        val outside = info.requestedPermissions.orEmpty().filterNot { it.startsWith(context.packageName) }
        assertEquals("Focus needs no permission at all", emptyList<String>(), outside)
    }

    // Expected test: architecture/T2
    @Test fun `only Android can bind the service`() {
        val service = context.packageManager.getServiceInfo(ComponentName(context, "dev.focus.app.service.FocusService"), 0)
        assertEquals("android.permission.BIND_ACCESSIBILITY_SERVICE", service.permission)
        assertTrue(!service.exported)
    }
}
