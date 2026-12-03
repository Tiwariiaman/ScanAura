package com.scanaura.queue.dto;
import com.scanaura.queue.enums.QueueTokenStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter; import lombok.Setter;
@Getter @Setter
public class QueueStatusRequest { @NotNull private QueueTokenStatus status; }
