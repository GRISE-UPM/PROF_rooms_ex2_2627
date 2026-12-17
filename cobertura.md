RoomBookingService
Element	Missed Instructions	Cov.	Missed Branches	Cov.	Missed	Cxty	Missed	Lines	Missed	Methods
Total	10 of 111	90 %	4 of 20	80 %	4	13	2	26	0	3
validate(RoomBookingService.BookingRequest, List)	1032	76 %	46	60 %	4	6	2	9	0	1
assignRoom(RoomBookingService.BookingRequest, List)	60	100 %	10	100 %	0	6	0	13	0	1
RoomBookingService(RoomBookingService.RoomSchedule, RoomBookingService.WaitingList)	9	100 %		n/a	0	1	0	4	0	1


La rama de validate no esta cubierta al 100% ya que el validate en nuestro grafo asumimos que es siempre cierto y los test solo cubren los caminos del grafo.