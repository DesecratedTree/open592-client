package com.jagex.game.runetek5.js5.request.remote;

import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.config.sequence.spot.SpotAnimationTypeList;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.deob.Class222;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub6_Sub2;
import com.jagex.game.runetek5.js5.Js5MasterIndex;
import com.jagex.game.runetek5.js5.Js5WorkerThread;
import com.jagex.game.runetek5.js5.request.FileWorker;
import com.jagex.game.runetek5.js5.request.Js5ResourceRequest;
import com.jagex.game.runetek5.js5.request.Js5WorkerRequestMessage;
import com.jagex.game.runetek5.js5.request.local.LocalRequester;
import com.jagex.game.runetek5.toolkit.opengl.effect.CubeMapSpecularEffect;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;

/** Coordinates local verification, network fetches and background group prefetch for one archive. */
public abstract class RemoteArchiveWorker extends FileWorker {
	private static final int FETCH = 0;
	private static final int VERIFY = 1;
	private static final int PREFETCH = 2;

	@OriginalMember(owner = "client!lv", name = "n", descriptor = "[B")
	private byte[] aByteArray56;

	@OriginalMember(owner = "client!lv", name = "t", descriptor = "Lclient!rt;")
	private Js5MasterIndex masterIndex;

	@OriginalMember(owner = "client!lv", name = "F", descriptor = "Z")
	private boolean aBoolean413;

	@OriginalMember(owner = "client!lv", name = "w", descriptor = "I")
	private int anInt4482 = 0;

	@OriginalMember(owner = "client!lv", name = "o", descriptor = "Lclient!ib;")
	private final CubeMapSpecularEffect aClass102_20 = new CubeMapSpecularEffect(16);

	@OriginalMember(owner = "client!lv", name = "J", descriptor = "I")
	private int anInt4489 = 0;

	@OriginalMember(owner = "client!lv", name = "G", descriptor = "Lclient!pk;")
	private final Class183 prefetchEntries = new Class183();

	@OriginalMember(owner = "client!lv", name = "L", descriptor = "J")
	private long cleanupCycle = 0L;

	@OriginalMember(owner = "client!lv", name = "h", descriptor = "Lclient!st;")
	private final Class222 cacheDataFile;

	@OriginalMember(owner = "client!lv", name = "j", descriptor = "I")
	private final int indexId;

	@OriginalMember(owner = "client!lv", name = "D", descriptor = "Z")
	private boolean aBoolean412;

	@OriginalMember(owner = "client!lv", name = "H", descriptor = "Lclient!pk;")
	private Class183 generalRequests;

	@OriginalMember(owner = "client!lv", name = "g", descriptor = "I")
	private final int tableCrc;

	@OriginalMember(owner = "client!lv", name = "k", descriptor = "I")
	private final int tableRevision;

	@OriginalMember(owner = "client!lv", name = "K", descriptor = "Z")
	private final boolean aBoolean414;

	@OriginalMember(owner = "client!lv", name = "i", descriptor = "Lclient!st;")
	private final Class222 masterIndexFile;

	@OriginalMember(owner = "client!lv", name = "l", descriptor = "Lclient!vn;")
	private final Js5WorkerThread standardRequester;

	@OriginalMember(owner = "client!lv", name = "B", descriptor = "Lclient!vl;")
	private final LocalRequester localRequester;

	@OriginalMember(owner = "client!lv", name = "x", descriptor = "Lclient!ec;")
	private Js5WorkerRequestMessage masterIndexRequest;

	protected RemoteArchiveWorker(int indexId, Class222 cache, Class222 indexFile, Js5WorkerThread network,
			LocalRequester local, int crc, int revision, boolean cleanup) {
		this.cacheDataFile = cache;
		this.indexId = indexId;
		if (this.cacheDataFile == null) {
			this.aBoolean412 = false;
		} else {
			this.aBoolean412 = true;
			this.generalRequests = new Class183();
		}
		this.tableCrc = crc;
		this.tableRevision = revision;
		this.aBoolean414 = cleanup;
		this.masterIndexFile = indexFile;
		this.standardRequester = network;
		this.localRequester = local;
		if (this.masterIndexFile != null) {
			this.masterIndexRequest = this.localRequester.method5432(this.masterIndexFile, this.indexId);
		}
	}

	public final int groupCount() {
		return this.masterIndex == null ? 0 : this.masterIndex.size;
	}

	@OriginalMember(owner = "client!lv", name = "a", descriptor = "(III)Lclient!ec;")
	private Js5WorkerRequestMessage method3518(@OriginalArg(0) int mode, @OriginalArg(2) int group) {
		Js5WorkerRequestMessage request = (Js5WorkerRequestMessage) this.aClass102_20.method2700((long) group);
		if (request != null && mode == FETCH && !request.highPriority && request.waiting) {
			request.method5684();
			request = null;
		}
		if (request == null) {
			if (mode == FETCH) {
				if (this.cacheDataFile == null || this.aByteArray56[group] == -1) {
					if (this.standardRequester.isUrgentRequestQueueFull()) {
						return null;
					}
					request = this.standardRequester.method5465(this.indexId, (byte) 2, true, group);
				} else {
					request = this.localRequester.method5432(this.cacheDataFile, group);
				}
			} else if (mode == VERIFY) {
				if (this.cacheDataFile == null) {
					throw new RuntimeException();
				}
				request = this.localRequester.method5431(this.cacheDataFile, group);
			} else if (mode == PREFETCH) {
				if (this.cacheDataFile == null) {
					throw new RuntimeException();
				}
				if (this.aByteArray56[group] != -1) {
					throw new RuntimeException();
				}
				if (this.standardRequester.isPrefetchRequestQueueFull()) {
					return null;
				}
				request = this.standardRequester.method5465(this.indexId, (byte) 2, false, group);
			} else {
				throw new RuntimeException();
			}
			this.aClass102_20.method2703((long) group, request);
		}
		if (request.waiting) {
			return null;
		}
		byte[] data = request.getData();
		if (!(request instanceof Class4_Sub1_Sub6_Sub2)) {
			try {
				verifyChecksum(group, data);
				this.standardRequester.errors = 0;
				this.standardRequester.response = 0;
			} catch (RuntimeException local213) {
				this.standardRequester.rekey();
				retryUrgent(group, request);
				return null;
			}
			data[data.length - 2] = (byte) (this.masterIndex.groupChecksums[group] >>> 8);
			data[data.length - 1] = (byte) this.masterIndex.groupChecksums[group];
			if (this.cacheDataFile != null) {
				this.localRequester.method5435(group, data, this.cacheDataFile);
				if (this.aByteArray56[group] != 1) {
					this.anInt4482++;
					this.aByteArray56[group] = 1;
				}
			}
			if (!request.highPriority) {
				request.method5684();
			}
			return request;
		}
		try {
			verifyChecksum(group, data);
			int revision = ((data[data.length - 2] & 0xFF) << 8) + (data[data.length - 1] & 0xFF);
			if (revision != (this.masterIndex.groupChecksums[group] & 0xFFFF)) {
				throw new RuntimeException();
			}
			if (this.aByteArray56[group] != 1) {
				this.anInt4482++;
				this.aByteArray56[group] = 1;
			}
			if (!request.highPriority) {
				request.method5684();
			}
			return request;
		} catch (Exception local412) {
			this.aByteArray56[group] = -1;
			retryUrgent(group, request);
			return null;
		}
	}

	// The last two bytes hold the revision and are excluded from the group CRC.
	private void verifyChecksum(int group, byte[] data) {
		if (data == null || data.length <= 2) {
			throw new RuntimeException();
		}
		SpotAnimationTypeList.aCRC32_1.reset();
		SpotAnimationTypeList.aCRC32_1.update(data, 0, data.length - 2);
		if ((int) SpotAnimationTypeList.aCRC32_1.getValue() != masterIndex.groupSizes[group]) {
			throw new RuntimeException();
		}
	}

	private void retryUrgent(int group, Js5WorkerRequestMessage request) {
		request.method5684();
		if (request.highPriority && !standardRequester.isUrgentRequestQueueFull()) {
			Js5ResourceRequest retry = standardRequester.method5465(indexId, (byte) 2, true, group);
			aClass102_20.method2703((long) group, retry);
		}
	}

	@OriginalMember(owner = "client!lv", name = "b", descriptor = "(II)[B")
	@Override
	public byte[] fetchgroup(@OriginalArg(1) int arg0) {
		@Pc(16) Js5WorkerRequestMessage local16 = this.method3518(FETCH, arg0);
		if (local16 == null) {
			return null;
		} else {
			@Pc(24) byte[] local24 = local16.getData();
			local16.method5684();
			return local24;
		}
	}

	public final void processBackgroundRequests() {
		if (this.generalRequests != null) {
			if (this.index() == null) {
				return;
			}
			@Pc(21) boolean local21;
			@Pc(28) Country local28;
			@Pc(34) int local34;
			@Pc(127) Country local127;
			if (this.aBoolean412) {
				local21 = true;
				for (local28 = this.generalRequests.method4140(); local28 != null; local28 = this.generalRequests.method4144()) {
					local34 = (int) local28.aLong224;
					if (this.aByteArray56[local34] == 0) {
						this.method3518(VERIFY, local34);
					}
					if (this.aByteArray56[local34] == 0) {
						local21 = false;
					} else {
						local28.method5684();
					}
				}
				while (this.anInt4489 < this.masterIndex.groupVersions.length) {
					if (this.masterIndex.groupVersions[this.anInt4489] == 0) {
						this.anInt4489++;
					} else {
						if (this.localRequester.requestCount >= 250) {
							local21 = false;
							break;
						}
						if (this.aByteArray56[this.anInt4489] == 0) {
							this.method3518(VERIFY, this.anInt4489);
						}
						if (this.aByteArray56[this.anInt4489] == 0) {
							local127 = new Country();
							local127.aLong224 = this.anInt4489;
							local21 = false;
							this.generalRequests.method4137(local127);
						}
						this.anInt4489++;
					}
				}
				if (local21) {
					this.anInt4489 = 0;
					this.aBoolean412 = false;
				}
			} else if (this.aBoolean413) {
				local21 = true;
				for (local28 = this.generalRequests.method4140(); local28 != null; local28 = this.generalRequests.method4144()) {
					local34 = (int) local28.aLong224;
					if (this.aByteArray56[local34] != 1) {
						this.method3518(PREFETCH, local34);
					}
					if (this.aByteArray56[local34] == 1) {
						local28.method5684();
					} else {
						local21 = false;
					}
				}
				while (this.anInt4489 < this.masterIndex.groupVersions.length) {
					if (this.masterIndex.groupVersions[this.anInt4489] == 0) {
						this.anInt4489++;
					} else {
						if (this.standardRequester.isPrefetchRequestQueueFull()) {
							local21 = false;
							break;
						}
						if (this.aByteArray56[this.anInt4489] != 1) {
							this.method3518(PREFETCH, this.anInt4489);
						}
						if (this.aByteArray56[this.anInt4489] != 1) {
							local127 = new Country();
							local127.aLong224 = this.anInt4489;
							local21 = false;
							this.generalRequests.method4137(local127);
						}
						this.anInt4489++;
					}
				}
				if (local21) {
					this.anInt4489 = 0;
					this.aBoolean413 = false;
				}
			} else {
				this.generalRequests = null;
			}
		}
		if (!this.aBoolean414 || this.cleanupCycle > Class168.now()) {
			return;
		}
		for (@Pc(325) Js5WorkerRequestMessage local325 = (Js5WorkerRequestMessage) this.aClass102_20.method2705(); local325 != null; local325 = (Js5WorkerRequestMessage) this.aClass102_20.method2704()) {
			if (!local325.waiting) {
				if (local325.isCompleted) {
					if (!local325.highPriority) {
						throw new RuntimeException();
					}
					local325.method5684();
				} else {
					local325.isCompleted = true;
				}
			}
		}
		this.cleanupCycle = Class168.now() + 1000L;
	}

	public final int verificationProgress() {
		if (this.masterIndex == null) {
			return 0;
		} else if (this.aBoolean412) {
			@Pc(25) Country local25 = this.generalRequests.method4140();
			return local25 == null ? 0 : (int) local25.aLong224;
		} else {
			return this.masterIndex.size;
		}
	}

	@OriginalMember(owner = "client!lv", name = "a", descriptor = "(IB)I")
	@Override
	public int completePercentage(@OriginalArg(0) int arg0) {
		@Pc(11) Js5WorkerRequestMessage local11 = (Js5WorkerRequestMessage) this.aClass102_20.method2700((long) arg0);
		return local11 == null ? 0 : local11.completePercentage();
	}

	public final void processPrefetchEntries() {
		if (this.generalRequests == null || this.index() == null) {
			return;
		}
		for (@Pc(23) Country local23 = this.prefetchEntries.method4140(); local23 != null; local23 = this.prefetchEntries.method4144()) {
			@Pc(29) int local29 = (int) local23.aLong224;
			if (local29 < 0 || local29 >= this.masterIndex.capacity || this.masterIndex.groupVersions[local29] == 0) {
				local23.method5684();
			} else {
				if (this.aByteArray56[local29] == 0) {
					this.method3518(VERIFY, local29);
				}
				if (this.aByteArray56[local29] == -1) {
					this.method3518(PREFETCH, local29);
				}
				if (this.aByteArray56[local29] == 1) {
					local23.method5684();
				}
			}
		}
	}

	public final int indexLoadPercentage() {
		if (this.index() == null) {
			return this.masterIndexRequest == null ? 0 : this.masterIndexRequest.completePercentage();
		} else {
			return 100;
		}
	}

	@OriginalMember(owner = "client!lv", name = "a", descriptor = "(II)V")
	@Override
	public void requestGroup(@OriginalArg(0) int arg0) {
		if (this.cacheDataFile == null) {
			return;
		}
		for (@Pc(14) Country local14 = this.prefetchEntries.method4140(); local14 != null; local14 = this.prefetchEntries.method4144()) {
			if (local14.aLong224 == (long) arg0) {
				return;
			}
		}
		@Pc(43) Country local43 = new Country();
		local43.aLong224 = arg0;
		this.prefetchEntries.method4137(local43);
	}

	public final void prefetchAll() {
		if (this.cacheDataFile != null) {
			this.aBoolean413 = true;
			if (this.generalRequests == null) {
				this.generalRequests = new Class183();
			}
		}
	}

	public final int cachedGroupCount() {
		return this.anInt4482;
	}

	@OriginalMember(owner = "client!lv", name = "a", descriptor = "(B)Lclient!rt;")
	@Override
	public Js5MasterIndex index() {
		if (this.masterIndex != null) {
			return this.masterIndex;
		}
		if (this.masterIndexRequest == null) {
			if (this.standardRequester.isUrgentRequestQueueFull()) {
				return null;
			}
			this.masterIndexRequest = this.standardRequester.method5465(255, (byte) 0, true, this.indexId);
		}
		if (this.masterIndexRequest.waiting) {
			return null;
		}
		@Pc(43) byte[] local43 = this.masterIndexRequest.getData();
		if (this.masterIndexRequest instanceof Class4_Sub1_Sub6_Sub2) {
			try {
				if (local43 == null) {
					throw new RuntimeException();
				}
				this.masterIndex = new Js5MasterIndex(local43, this.tableCrc);
				if (this.masterIndex.revision != this.tableRevision) {
					throw new RuntimeException();
				}
			} catch (@Pc(133) RuntimeException local133) {
				this.masterIndex = null;
				if (this.standardRequester.isUrgentRequestQueueFull()) {
					this.masterIndexRequest = null;
				} else {
					this.masterIndexRequest = this.standardRequester.method5465(255, (byte) 0, true, this.indexId);
				}
				return null;
			}
		} else {
			try {
				if (local43 == null) {
					throw new RuntimeException();
				}
				this.masterIndex = new Js5MasterIndex(local43, this.tableCrc);
			} catch (@Pc(63) RuntimeException local63) {
				this.standardRequester.rekey();
				this.masterIndex = null;
				if (this.standardRequester.isUrgentRequestQueueFull()) {
					this.masterIndexRequest = null;
				} else {
					this.masterIndexRequest = this.standardRequester.method5465(255, (byte) 0, true, this.indexId);
				}
				return null;
			}
			if (this.masterIndexFile != null) {
				this.localRequester.method5435(this.indexId, local43, this.masterIndexFile);
			}
		}
		this.masterIndexRequest = null;
		if (this.cacheDataFile != null) {
			this.aByteArray56 = new byte[this.masterIndex.capacity];
			this.anInt4482 = 0;
		}
		return this.masterIndex;
	}
}
