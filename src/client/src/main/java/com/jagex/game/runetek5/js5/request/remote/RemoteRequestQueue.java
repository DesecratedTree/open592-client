package com.jagex.game.runetek5.js5.request.remote;

import com.jagex.game.runetek5.deob.Class229;
import com.jagex.game.runetek5.js5.request.Js5ResourceRequest;
import java.io.IOException;
import org.openrs2.deob.annotation.OriginalMember;

/** Separate pending and in-flight lists for each of the two JS5 priority levels. */
public final class RemoteRequestQueue {
	private static final int LIMIT = 20;

	@OriginalMember(owner = "client!vn", name = "j", descriptor = "Lclient!tn;")
	private final Class229 pendingUrgentRequests = new Class229();

	@OriginalMember(owner = "client!vn", name = "s", descriptor = "Lclient!tn;")
	private final Class229 inFlightUrgentRequests = new Class229();

	@OriginalMember(owner = "client!vn", name = "t", descriptor = "Lclient!tn;")
	private final Class229 prefetchRequests = new Class229();

	@OriginalMember(owner = "client!vn", name = "u", descriptor = "Lclient!tn;")
	private final Class229 pendingPrefetchRequests = new Class229();

	@FunctionalInterface
	public interface Sender {
		void send(boolean urgent, int reference) throws IOException;
	}

	public int urgentCount() {
		return pendingUrgentRequests.method5093() + inFlightUrgentRequests.method5093();
	}

	public int prefetchCount() {
		return prefetchRequests.method5093() + pendingPrefetchRequests.method5093();
	}

	public Js5ResourceRequest enqueue(int archive, byte padding, boolean urgent, int group) {
		if ((urgent ? urgentCount() : prefetchCount()) >= LIMIT) {
			throw new RuntimeException();
		}
		Js5ResourceRequest request = new Js5ResourceRequest();
		request.indexReference = (archive << 16) + group;
		request.highPriority = urgent;
		request.aByte24 = padding;
		(urgent ? pendingUrgentRequests : prefetchRequests).method5088(request);
		return request;
	}

	public void sendPending(Sender sender) throws IOException {
		send(pendingUrgentRequests, inFlightUrgentRequests, true, sender);
		send(prefetchRequests, pendingPrefetchRequests, false, sender);
	}

	private static void send(Class229 pending, Class229 inFlight, boolean urgent, Sender sender) throws IOException {
		for (Js5ResourceRequest request = (Js5ResourceRequest) pending.method5089();
				request != null; request = (Js5ResourceRequest) pending.method5092()) {
			sender.send(urgent, (int) request.indexReference);
			inFlight.method5088(request);
		}
	}

	public void requeueInFlight() {
		requeue(inFlightUrgentRequests, pendingUrgentRequests);
		requeue(pendingPrefetchRequests, prefetchRequests);
	}

	private static void requeue(Class229 inFlight, Class229 pending) {
		Js5ResourceRequest request;
		while ((request = (Js5ResourceRequest) inFlight.method5091()) != null) {
			pending.method5088(request);
		}
	}

	public Js5ResourceRequest findInFlight(long reference, boolean prefetch) throws IOException {
		Class229 requests = prefetch ? pendingPrefetchRequests : inFlightUrgentRequests;
		for (Js5ResourceRequest request = (Js5ResourceRequest) requests.method5089();
				request != null; request = (Js5ResourceRequest) requests.method5092()) {
			if (request.indexReference == reference) {
				return request;
			}
		}
		throw new IOException();
	}

	public void complete(Js5ResourceRequest request) {
		request.method4662();
		request.waiting = false;
	}
}
