package com.pedro.library.base

import com.pedro.encoder.utils.CodecUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** [[topic:hdr-hlg10]] When HDR may be prepared and what the direct session targets. */
class HdrRequirementsTest {

  private fun check(api: Int = 34, cam2: Boolean = true, hlg: Boolean = true,
                    mime: String? = CodecUtil.H265_MIME, rec: Boolean = false) =
    HdrRequirements.check(api, cam2, hlg, mime, rec)

  @Test fun `capable setup passes`() = assertNull(check())
  @Test fun `old api refused`() = assertNotNull(check(api = 32))
  @Test fun `non camera2 refused`() = assertNotNull(check(cam2 = false))
  @Test fun `no hlg camera refused`() = assertNotNull(check(hlg = false))
  @Test fun `h264 refused`() = assertNotNull(check(mime = CodecUtil.H264_MIME))
  @Test fun `separate record resolution refused`() = assertNotNull(check(rec = true))

  @Test fun `hlg10 constant matches DynamicRangeProfiles`() = assertEquals(2L, HdrRequirements.HLG10_PROFILE)

  @Test fun `outputs preview and encoder while streaming`() =
    assertEquals(listOf("p", "e"), HdrRequirements.outputs("p", "e", includeEncoder = true))

  @Test fun `outputs preview only when idle`() =
    assertEquals(listOf("p"), HdrRequirements.outputs("p", "e", includeEncoder = false))

  @Test fun `outputs encoder only without preview`() =
    assertEquals(listOf("e"), HdrRequirements.outputs(null, "e", includeEncoder = true))

  @Test fun `nothing to render stops the camera`() =
    assertEquals(emptyList<String>(), HdrRequirements.outputs<String>(null, "e", includeEncoder = false))
}
