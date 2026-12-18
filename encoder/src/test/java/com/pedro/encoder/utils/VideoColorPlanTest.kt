package com.pedro.encoder.utils

import android.media.MediaCodecInfo
import android.media.MediaFormat
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** [[topic:hdr-hlg10]] Colour signalling per encode mode. */
class VideoColorPlanTest {

  @Test
  fun `hdr is BT2020 HLG limited Main10 and patches SPS to 9-18-9`() {
    val plan = VideoColorPlan.forEncode(CodecUtil.H265_MIME, -1, forceBt709 = false, hdrHlg10 = true)
    assertEquals(MediaFormat.COLOR_STANDARD_BT2020, plan.colorStandard)
    assertEquals(MediaFormat.COLOR_TRANSFER_HLG, plan.colorTransfer)
    assertEquals(MediaFormat.COLOR_RANGE_LIMITED, plan.colorRange)
    assertEquals(MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10, plan.profile)
    assertArrayEquals(intArrayOf(9, 18, 9), plan.spsColour)
  }

  @Test
  fun `hdr never writes BT709 even when forceBt709 is also on`() {
    val plan = VideoColorPlan.forEncode(CodecUtil.H265_MIME, -1, forceBt709 = true, hdrHlg10 = true)
    assertEquals(MediaFormat.COLOR_STANDARD_BT2020, plan.colorStandard)
    assertArrayEquals(intArrayOf(9, 18, 9), plan.spsColour)
  }

  @Test
  fun `hdr forces Main10 over an 8-bit profile`() {
    val plan = VideoColorPlan.forEncode(CodecUtil.H265_MIME,
      MediaCodecInfo.CodecProfileLevel.HEVCProfileMain, forceBt709 = false, hdrHlg10 = true)
    assertEquals(MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10, plan.profile)
  }

  @Test(expected = IllegalArgumentException::class)
  fun `hdr refuses H264`() {
    VideoColorPlan.forEncode(CodecUtil.H264_MIME, -1, forceBt709 = false, hdrHlg10 = true)
  }

  @Test
  fun `sdr bt709 unchanged`() {
    val plan = VideoColorPlan.forEncode(CodecUtil.H264_MIME, 8, forceBt709 = true, hdrHlg10 = false)
    assertEquals(MediaFormat.COLOR_STANDARD_BT709, plan.colorStandard)
    assertEquals(MediaFormat.COLOR_TRANSFER_SDR_VIDEO, plan.colorTransfer)
    assertEquals(8, plan.profile)
    assertArrayEquals(intArrayOf(1, 1, 1), plan.spsColour)
  }

  @Test
  fun `default sets nothing and leaves the SPS alone`() {
    val plan = VideoColorPlan.forEncode(CodecUtil.H265_MIME, -1, forceBt709 = false, hdrHlg10 = false)
    assertNull(plan.colorStandard)
    assertNull(plan.spsColour)
    assertEquals(-1, plan.profile)
  }
}
