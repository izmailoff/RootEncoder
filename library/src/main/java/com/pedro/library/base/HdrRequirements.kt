/*
 * Copyright (C) 2024 pedroSG94.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.pedro.library.base

import com.pedro.encoder.utils.CodecUtil

/**
 * [[topic:hdr-hlg10]] The pure rules behind StreamBase's HDR (HLG10) mode, unit-tested without a
 * device: when prepareVideo(hdr = true) is allowed, and which surfaces the direct camera session
 * targets.
 */
object HdrRequirements {

  /** android.hardware.camera2.params.DynamicRangeProfiles.HLG10 (API 33) — inlined so this object
   *  loads on older APIs. */
  const val HLG10_PROFILE: Long = 0x2L

  const val MIN_API = 33

  /** Null when HDR may be prepared, else the reason it may not. */
  @JvmStatic
  fun check(
    apiLevel: Int,
    isCamera2Source: Boolean,
    hlg10Camera: Boolean,
    mime: String?,
    differentRecordResolution: Boolean,
  ): String? = when {
    apiLevel < MIN_API -> "HDR (HLG10) needs API $MIN_API+, device is $apiLevel"
    !isCamera2Source -> "HDR (HLG10) needs a Camera2Source video source"
    mime != CodecUtil.H265_MIME -> "HDR (HLG10) needs H.265, video codec is $mime"
    differentRecordResolution -> "HDR (HLG10) does not support a separate record resolution"
    !hlg10Camera -> "This camera does not advertise HLG10 capture"
    else -> null
  }

  /** The direct session's outputs: preview first (if any), then the encoder while it needs frames. */
  @JvmStatic
  fun <S : Any> outputs(preview: S?, encoder: S?, includeEncoder: Boolean): List<S> =
    listOfNotNull(preview, if (includeEncoder) encoder else null)
}
